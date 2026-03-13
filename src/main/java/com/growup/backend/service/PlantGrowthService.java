package com.growup.backend.service;

import com.growup.backend.models.PlantGrowth;
import com.growup.backend.repositories.PlantGrowthRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class PlantGrowthService {

    private final PlantGrowthRepository repository;

    public PlantGrowthService(PlantGrowthRepository repository) {
        this.repository = repository;
    }

    /* =====================================================
       SAVE + GROWTH ANALYTICS
    ===================================================== */

    public PlantGrowth save(PlantGrowth growth) {
        if (growth == null) {
            throw new IllegalArgumentException("PlantGrowth cannot be null");
        }

        // 1️⃣ Auto timestamp if not provided
        if (growth.getTimestamp() == null) {
            growth.setTimestamp(LocalDateTime.now());
        }

        /* =========================
           Calculate Growth Rate
        ========================== */
        
        // Find previous records for this plant
        if (growth.getPlantName() != null && !growth.getPlantName().isBlank()) {
            List<PlantGrowth> previousRecords = repository.findByPlantNameOrderByTimestampDesc(growth.getPlantName());

            if (!previousRecords.isEmpty() && previousRecords.size() > 1) {
                PlantGrowth previous = previousRecords.get(1); // Get second most recent

                if (previous != null && previous.getHeight() != null && growth.getHeight() != null) {
                    double heightDiff = growth.getHeight() - previous.getHeight();
                    long daysDiff = ChronoUnit.DAYS.between(previous.getTimestamp(), growth.getTimestamp());

                    if (daysDiff > 0) {
                        double growthRate = heightDiff / daysDiff;
                        growth.setGrowthRate(growthRate);

                        // Stunted growth detection (less than 0.5 cm/day for kale)
                        growth.setStunted(growthRate < 0.5);
                    }
                }
            }
        }

        /* =========================
           Disease Detection
        ========================== */
        
        // Health below 70% indicates potential disease
        if (growth.getHealthPercent() != null) {
            growth.setDiseased(growth.getHealthPercent() < 70);
        }

        /* =========================
           Auto-determine Growth Stage
        ========================== */
        
        if (growth.getGrowthStage() == null && growth.getHeight() != null) {
            if (growth.getHeight() < 5) {
                growth.setGrowthStage("Seedling");
            } else if (growth.getHeight() < 15) {
                growth.setGrowthStage("Vegetative");
            } else {
                growth.setGrowthStage("Mature");
            }
        }

        return repository.save(growth);
    }

    /* =====================================================
       GET ALL GROWTH RECORDS (with pagination)
    ===================================================== */

    public Page<PlantGrowth> getAll(Pageable pageable) {
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null");
        }
        return repository.findAll(pageable);
    }

    /* =====================================================
       GET LATEST GROWTH RECORD
    ===================================================== */

    public Optional<PlantGrowth> getLatest() {
        return repository.findFirstByOrderByTimestampDesc();
    }

    /* =====================================================
       GET BY DATE RANGE (with pagination)
    ===================================================== */

    public Page<PlantGrowth> getByDateRange(LocalDateTime start, LocalDateTime end, Pageable pageable) {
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
       GET LAST 7 DAYS (Weekly Growth)
    ===================================================== */

    public List<PlantGrowth> getLast7Days() {
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusDays(7);
        return repository.findByTimestampBetweenOrderByTimestampDesc(start, end);
    }

    /* =====================================================
       GET LAST 14 DAYS (Bi-weekly Growth)
    ===================================================== */

    public List<PlantGrowth> getLast14Days() {
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusDays(14);
        return repository.findByTimestampBetweenOrderByTimestampDesc(start, end);
    }

    /* =====================================================
       GET BY DEVICE ID (with pagination)
    ===================================================== */

    public Page<PlantGrowth> getByDeviceId(String deviceId, Pageable pageable) {
        if (deviceId == null || deviceId.isBlank()) {
            throw new IllegalArgumentException("Device ID cannot be null or empty");
        }
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null");
        }
        return repository.findByDeviceId(deviceId, pageable);
    }

    /* =====================================================
       GET BY PLANT NAME (with pagination)
    ===================================================== */

    public Page<PlantGrowth> getByPlantName(String plantName, Pageable pageable) {
        if (plantName == null || plantName.isBlank()) {
            throw new IllegalArgumentException("Plant name cannot be null or empty");
        }
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null");
        }
        return repository.findByPlantName(plantName, pageable);
    }

    /* =====================================================
       GET BY SPECIES (with pagination)
    ===================================================== */

    public Page<PlantGrowth> getBySpecies(String species, Pageable pageable) {
        if (species == null || species.isBlank()) {
            throw new IllegalArgumentException("Species cannot be null or empty");
        }
        if (pageable == null) {
            throw new IllegalArgumentException("Pageable cannot be null");
        }
        return repository.findBySpecies(species, pageable);
    }
}
