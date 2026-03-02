package com.growup.backend.service;

import com.growup.backend.models.MLResult;
import com.growup.backend.repositories.MLResultRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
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
        return repository.save(result);
    }

    /**
     * Get all results within a time range.
     * Used for frontend history view.
     */
    public List<MLResult> getHistory(LocalDateTime start, LocalDateTime end) {
        return repository.findByRecordedAtBetween(start, end);
    }

    /**
     * Get results from a specific device.
     * Useful if you scale to multiple Raspberry Pi devices.
     */
    public List<MLResult> getByDevice(String deviceId) {
        return repository.findByDeviceId(deviceId);
    }

    /**
     * Get results from a device within a time range.
     */
    public List<MLResult> getByDeviceAndDateRange(
            String deviceId,
            LocalDateTime start,
            LocalDateTime end
    ) {
        return repository.findByDeviceIdAndRecordedAtBetween(
                deviceId,
                start,
                end
        );
    }

    /**
     * Get latest ML result.
     * Useful for dashboard "live status".
     */
    public Optional<MLResult> getLatest() {
        return repository.findTop1ByOrderByRecordedAtDesc()
                .stream()
                .findFirst();
    }
}