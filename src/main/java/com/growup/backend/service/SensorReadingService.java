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
        if (reading == null) throw new IllegalArgumentException("SensorReading cannot be null");

        if (reading.getTimestamp() == null) reading.setTimestamp(LocalDateTime.now());

        double score = 100;
        boolean phAlert = false, temperatureAlert = false, dissolvedOxygenAlert = false,
                waterLevelAlert = false, waterFlowAlert = false, ammoniaAlert = false;
        String overallStatus = "NORMAL";

        // pH
        if (reading.getPhLevel() != null) {
            double ph = reading.getPhLevel();
            if (ph < 6.5 || ph > 7.5) { score -= 20; phAlert = true; overallStatus = "ATTENTION"; }
            else if (ph < 6.7 || ph > 7.3) score -= 10;
        }

        // Water Temp
        if (reading.getWaterTemp() != null) {
            double temp = reading.getWaterTemp();
            if (temp < 20 || temp > 26) { score -= 15; temperatureAlert = true; overallStatus = "ATTENTION"; }
            else if (temp < 21 || temp > 25) score -= 5;
        }

        // Dissolved Oxygen
        if (reading.getDissolvedOxygen() != null) {
            double doLevel = reading.getDissolvedOxygen();
            if (doLevel < 5.0 || doLevel > 8.0) { score -= 15; dissolvedOxygenAlert = true; overallStatus = "ATTENTION"; }
            else if (doLevel < 5.5 || doLevel > 7.5) score -= 8;
        }

        // Water Level
        if (reading.getWaterLevel() != null) {
            double level = reading.getWaterLevel();
            if (level < 20 || level > 80) { score -= 15; waterLevelAlert = true; overallStatus = "CRITICAL"; }
            else if (level < 30 || level > 75) score -= 8;
        }

        // Water Flow
        if (reading.getWaterFlow() != null) {
            double flow = reading.getWaterFlow();
            if (flow < 0.5 || flow > 2.0) { score -= 12; waterFlowAlert = true; overallStatus = "ATTENTION"; }
        }

        // Ammonia
        if (reading.getAmmonia() != null) {
            double ammonia = reading.getAmmonia();
            if (ammonia > 0.05) { score -= 20; ammoniaAlert = true; overallStatus = "CRITICAL"; }
            else if (ammonia > 0.02) { score -= 10; overallStatus = "ATTENTION"; }
        }

        // Optional Humidity
        if (reading.getHumidity() != null && (reading.getHumidity() < 40 || reading.getHumidity() > 90)) score -= 5;

        score = Math.max(0, Math.min(100, score));

        // Health Status
        String healthStatus;
        if (score >= 85) healthStatus = "Excellent";
        else if (score >= 70) healthStatus = "Good";
        else if (score >= 50) healthStatus = "Warning";
        else { healthStatus = "Critical"; overallStatus = "CRITICAL"; }

        // Attach analytics
        reading.setWaterQualityScore(score);
        reading.setHealthStatus(healthStatus);
        reading.setPhAlert(phAlert);
        reading.setTemperatureAlert(temperatureAlert);
        reading.setDissolvedOxygenAlert(dissolvedOxygenAlert);
        reading.setWaterLevelAlert(waterLevelAlert);
        reading.setWaterFlowAlert(waterFlowAlert);
        reading.setAmmoniaAlert(ammoniaAlert);
        reading.setOverallStatus(overallStatus);

        return repository.save(reading);
    }

    /* =====================================================
       GET ALL READINGS
    ===================================================== */
    public Page<SensorReading> getAll(Pageable pageable) {
        if (pageable == null) throw new IllegalArgumentException("Pageable cannot be null");
        return repository.findAll(pageable);
    }

    public Optional<SensorReading> getLatest() {
        return repository.findFirstByOrderByTimestampDesc();
    }

    public Page<SensorReading> getByDateRange(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        if (start == null || end == null) throw new IllegalArgumentException("Start and end dates cannot be null");
        if (start.isAfter(end)) throw new IllegalArgumentException("Start date cannot be after end date");
        if (pageable == null) throw new IllegalArgumentException("Pageable cannot be null");
        return repository.findByTimestampBetween(start, end, pageable);
    }

    /* =====================================================
       LAST 24 / 7 / 30 DAYS & N HOURS
    ===================================================== */
    public List<SensorReading> getLast24Hours() {
        return getLastNHours(24);
    }

    public List<SensorReading> getLast7Days() {
        return getLastNHours(7 * 24);
    }

    public List<SensorReading> getLast30Days() {
        return getLastNHours(30 * 24);
    }

    public List<SensorReading> getLastNHours(int hours) {
        if (hours <= 0) throw new IllegalArgumentException("Hours must be > 0");

        Optional<SensorReading> latestOpt = repository.findFirstByOrderByTimestampDesc();
        if (latestOpt.isEmpty()) return List.of();

        LocalDateTime latest = latestOpt.get().getTimestamp();
        LocalDateTime from = latest.minusHours(hours);
        return repository.findByTimestampBetweenOrderByTimestampAsc(from, latest);
    }

    /* =====================================================
       GET BY ALERT STATUS
    ===================================================== */
    public List<SensorReading> getByAlertStatus(String status) {
        if (status == null || status.isBlank()) throw new IllegalArgumentException("Status is required");
        if (!status.matches("NORMAL|ATTENTION|CRITICAL")) throw new IllegalArgumentException("Invalid status");

        return repository.findByOverallStatus(status);
    }
}