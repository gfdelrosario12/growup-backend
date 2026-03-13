package com.growup.backend.service;

import com.growup.backend.models.MLResult;
import com.growup.backend.repositories.MLResultRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class MLResultService {

    private final MLResultRepository repository;

    public MLResultService(MLResultRepository repository) {
        this.repository = repository;
    }

    /**
     * Save ML result from IoT device.
     * Timestamp is automatically handled by the entity (@PrePersist).
     */
    public MLResult save(MLResult result) {
        if (result == null) {
            throw new IllegalArgumentException("MLResult cannot be null");
        }
        return repository.save(result);
    }

    /**
     * Get all results within a time range with pagination.
     * Used for frontend history view.
     */
    public Page<MLResult> getHistory(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end dates cannot be null");
        }
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        return repository.findByRecordedAtBetween(start, end, pageable);
    }

    /**
     * Get results from a specific device with pagination.
     * Useful if you scale to multiple Raspberry Pi devices.
     */
    public Page<MLResult> getByDevice(String deviceId, Pageable pageable) {
        if (deviceId == null || deviceId.isBlank()) {
            throw new IllegalArgumentException("Device ID cannot be null or empty");
        }
        return repository.findByDeviceId(deviceId, pageable);
    }

    /**
     * Get results from a device within a time range with pagination.
     */
    public Page<MLResult> getByDeviceAndDateRange(
            String deviceId,
            LocalDateTime start,
            LocalDateTime end,
            Pageable pageable
    ) {
        if (deviceId == null || deviceId.isBlank()) {
            throw new IllegalArgumentException("Device ID cannot be null or empty");
        }
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end dates cannot be null");
        }
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        return repository.findByDeviceIdAndRecordedAtBetween(
                deviceId,
                start,
                end,
                pageable
        );
    }

    /**
     * Get latest ML result.
     * Useful for dashboard "live status".
     */
    public Optional<MLResult> getLatest() {
        return repository.findFirstByOrderByRecordedAtDesc();
    }
}