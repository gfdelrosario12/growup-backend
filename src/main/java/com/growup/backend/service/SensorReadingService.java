package com.growup.backend.service;

import com.growup.backend.models.SensorReading;
import com.growup.backend.repositories.SensorReadingRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SensorReadingService {

    private final SensorReadingRepository repository;

    public SensorReadingService(SensorReadingRepository repository) {
        this.repository = repository;
    }

    /* =====================================================
       SAVE + BACKEND ANALYTICS
    ===================================================== */

    public SensorReading save(SensorReading reading) {

        if (reading == null) {
            throw new IllegalArgumentException("SensorReading cannot be null");
        }

        if (reading.getTimestamp() == null) {
            reading.setTimestamp(LocalDateTime.now());
        }

        double score = 100;

        Boolean phAlert = false;
        Boolean temperatureAlert = false;
        Boolean humidityAlert = false;
        Boolean waterLevelAlert = false;
        Boolean waterFlowAlert = false;

        String overallStatus = "NORMAL";

        /* =========================
           pH Validation
        ========================== */

        if (reading.getPhLevel() != null) {

            double ph = reading.getPhLevel();

            if (ph < 6.5 || ph > 7.5) {
                score -= 20;
                phAlert = true;
                overallStatus = "ATTENTION";
            } else if (ph < 6.7 || ph > 7.3) {
                score -= 10;
            }
        }

        /* =========================
           Water Temperature
        ========================== */

        if (reading.getWaterTemp() != null) {

            double temp = reading.getWaterTemp();

            if (temp < 20 || temp > 26) {
                score -= 15;
                temperatureAlert = true;
                overallStatus = "ATTENTION";
            } else if (temp < 21 || temp > 25) {
                score -= 5;
            }
        }

        /* =========================
           Humidity
        ========================== */

        if (reading.getHumidity() != null) {

            double humidity = reading.getHumidity();

            if (humidity < 40 || humidity > 90) {
                score -= 10;
                humidityAlert = true;
                overallStatus = "ATTENTION";
            } else if (humidity < 50 || humidity > 80) {
                score -= 5;
            }
        }

        /* =========================
           Water Level
        ========================== */

        if (reading.getWaterLevel() != null) {

            double level = reading.getWaterLevel();

            if (level < 20 || level > 80) {
                score -= 15;
                waterLevelAlert = true;
                overallStatus = "CRITICAL";
            } else if (level < 30 || level > 75) {
                score -= 8;
            }
        }

        /* =========================
           Water Flow
        ========================== */

        if (reading.getWaterFlow() != null) {

            double flow = reading.getWaterFlow();

            if (flow < 0.5 || flow > 2.0) {
                score -= 12;
                waterFlowAlert = true;
                overallStatus = "ATTENTION";
            }
        }

        score = Math.max(0, Math.min(100, score));

        /* =========================
           Health Status
        ========================== */

        String healthStatus;

        if (score >= 85) {
            healthStatus = "Excellent";
        } else if (score >= 70) {
            healthStatus = "Good";
        } else if (score >= 50) {
            healthStatus = "Warning";
        } else {
            healthStatus = "Critical";
        }

        if (healthStatus.equals("Critical")) {
            overallStatus = "CRITICAL";
        }

        reading.setWaterQualityScore(score);
        reading.setHealthStatus(healthStatus);

        reading.setPhAlert(phAlert);
        reading.setTemperatureAlert(temperatureAlert);
        reading.setHumidityAlert(humidityAlert);
        reading.setWaterLevelAlert(waterLevelAlert);
        reading.setWaterFlowAlert(waterFlowAlert);

        reading.setOverallStatus(overallStatus);

        return repository.save(reading);
    }

    /* =====================================================
       GET ALL
    ===================================================== */

    public Page<SensorReading> getAll(Pageable pageable) {

        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null");
        }

        return repository.findAll(pageable);
    }

    /* =====================================================
       GET LATEST
    ===================================================== */

    public Optional<SensorReading> getLatest() {
        return repository.findFirstByOrderByTimestampDesc();
    }

    /* =====================================================
       GET LAST 24 HOURS
    ===================================================== */

    public List<SensorReading> getLast24Hours() {

        Optional<SensorReading> latest = repository.findFirstByOrderByTimestampDesc();

        if (latest.isEmpty()) {
            return List.of();
        }

        LocalDateTime latestTime = latest.get().getTimestamp();
        LocalDateTime startTime = latestTime.minusHours(24);

        return repository.findByTimestampBetweenOrderByTimestampAsc(startTime, latestTime);
    }

    /* =====================================================
       GET LAST 7 DAYS
    ===================================================== */

    public List<SensorReading> getLast7Days() {

        Optional<SensorReading> latest = repository.findFirstByOrderByTimestampDesc();

        if (latest.isEmpty()) {
            return List.of();
        }

        LocalDateTime latestTime = latest.get().getTimestamp();
        LocalDateTime startTime = latestTime.minusDays(7);

        return repository.findByTimestampBetweenOrderByTimestampAsc(startTime, latestTime);
    }

    /* =====================================================
       GET LAST 30 DAYS
    ===================================================== */

    public List<SensorReading> getLast30Days() {

        Optional<SensorReading> latest = repository.findFirstByOrderByTimestampDesc();

        if (latest.isEmpty()) {
            return List.of();
        }

        LocalDateTime latestTime = latest.get().getTimestamp();
        LocalDateTime startTime = latestTime.minusDays(30);

        return repository.findByTimestampBetweenOrderByTimestampAsc(startTime, latestTime);
    }

    /* =====================================================
       GET LAST N HOURS
    ===================================================== */

    public List<SensorReading> getLastNHours(Integer hours) {

        if (hours == null || hours <= 0) {
            throw new IllegalArgumentException("Hours must be greater than 0");
        }

        Optional<SensorReading> latest = repository.findFirstByOrderByTimestampDesc();

        if (latest.isEmpty()) {
            return List.of();
        }

        LocalDateTime latestTime = latest.get().getTimestamp();
        LocalDateTime startTime = latestTime.minusHours(hours);

        return repository.findByTimestampBetweenOrderByTimestampAsc(startTime, latestTime);
    }

    /* =====================================================
       GET DATE RANGE
    ===================================================== */

    public Page<SensorReading> getByDateRange(
            LocalDateTime start,
            LocalDateTime end,
            Pageable pageable
    ) {

        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end dates cannot be null");
        }

        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        return repository.findByTimestampBetween(start, end, pageable);
    }

    /* =====================================================
       GET BY ALERT STATUS
    ===================================================== */

    public List<SensorReading> getByAlertStatus(String status) {

        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }

        return repository.findByOverallStatusOrderByTimestampDesc(status);
    }

}