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

        // 1️⃣ Auto timestamp if not provided
        if (reading.getTimestamp() == null) {
            reading.setTimestamp(LocalDateTime.now());
        }

        double score = 100;
        boolean phAlert = false;
        boolean temperatureAlert = false;
        boolean humidityAlert = false;
        boolean waterLevelAlert = false;
        boolean waterFlowAlert = false;
        String overallStatus = "NORMAL";

        /* =========================
           pH Validation (6.5 - 7.5)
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
           Water Temperature (20 - 26°C)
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
           Humidity Check (40 - 90% optimal for most plants)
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
           Water Level (safe range varies by system)
        ========================== */
        if (reading.getWaterLevel() != null) {
            double level = reading.getWaterLevel();

            // Assuming 20-80% is safe range
            if (level < 20 || level > 80) {
                score -= 15;
                waterLevelAlert = true;
                overallStatus = "CRITICAL";
            } else if (level < 30 || level > 75) {
                score -= 8;
            }
        }

        /* =========================
           Water Flow (0.5 - 2.0 L/min for aquaponics)
        ========================== */
        if (reading.getWaterFlow() != null) {
            double flow = reading.getWaterFlow();

            if (flow < 0.5 || flow > 2.0) {
                score -= 12;
                waterFlowAlert = true;
                overallStatus = "ATTENTION";
            }
        }

        // Clamp score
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

        // If critical health, set overall to CRITICAL
        if (healthStatus.equals("Critical")) {
            overallStatus = "CRITICAL";
        }

        // Attach analytics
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
       GET ALL READINGS (with pagination)
    ===================================================== */

    public Page<SensorReading> getAll(Pageable pageable) {
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null");
        }
        return repository.findAll(pageable);
    }

    /* =====================================================
       GET LATEST READING (returns Optional)
    ===================================================== */

    public Optional<SensorReading> getLatest() {
        return repository.findFirstByOrderByTimestampDesc();
    }

    /* =====================================================
       GET BY DATE RANGE (with pagination)
    ===================================================== */

    public Page<SensorReading> getByDateRange(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end dates cannot be null");
        }
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null");
        }
        return repository.findByTimestampBetween(start, end, pageable);
    }

    /* =====================================================
       GET LAST 24 HOURS (without pagination - for charts)
       Uses the latest timestamp in DB as reference point
    ===================================================== */

    public List<SensorReading> getLast24Hours() {
        // Get the latest timestamp from database
        Optional<SensorReading> latestReadingOpt = repository.findFirstByOrder
