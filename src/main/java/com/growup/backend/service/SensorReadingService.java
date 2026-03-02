package com.growup.backend.service;

import com.growup.backend.models.SensorReading;
import com.growup.backend.repositories.SensorReadingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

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

        // 1️⃣ Auto timestamp if not provided
        if (reading.getTimestamp() == null) {
            reading.setTimestamp(LocalDateTime.now());
        }

        double score = 100;

        boolean phAlert = false;
        boolean temperatureAlert = false;

        /* =========================
           pH Validation (6.5 - 7.5)
        ========================== */
        if (reading.getPhLevel() != null) {
            double ph = reading.getPhLevel();

            if (ph < 6.5 || ph > 7.5) {
                score -= 20;
                phAlert = true;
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
            } else if (temp < 21 || temp > 25) {
                score -= 5;
            }
        }

        /* =========================
           Optional Humidity Check
        ========================== */
        if (reading.getHumidity() != null) {
            if (reading.getHumidity() < 40 || reading.getHumidity() > 90) {
                score -= 5;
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

        // Attach analytics
        reading.setWaterQualityScore(score);
        reading.setHealthStatus(healthStatus);
        reading.setPhAlert(phAlert);
        reading.setTemperatureAlert(temperatureAlert);

        return repository.save(reading);
    }

    /* =====================================================
       GET ALL READINGS
    ===================================================== */

    public List<SensorReading> getAll() {
        return repository.findAll();
    }

    /* =====================================================
       GET LATEST READING (STRICT MODE)
    ===================================================== */

    public SensorReading getLatest() {
        return repository.findTopByOrderByTimestampDesc()
                .orElseThrow(() ->
                        new RuntimeException("No sensor readings found in database"));
    }

    /* =====================================================
       GET BY DATE RANGE
    ===================================================== */

    public List<SensorReading> getByDateRange(LocalDateTime start, LocalDateTime end) {
        return repository.findByTimestampBetween(start, end);
    }

    /* =====================================================
       GET LAST 24 HOURS
    ===================================================== */

    public List<SensorReading> getLast24Hours() {

        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusHours(24);

        return repository.findByTimestampBetween(start, end);
    }
}