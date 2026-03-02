package com.growup.backend.repositories;

import com.growup.backend.models.MLResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MLResultRepository extends JpaRepository<MLResult, Long> {

    // Get results within a time range (for frontend history)
    List<MLResult> findByRecordedAtBetween(
            LocalDateTime start,
            LocalDateTime end
    );

    // Optional: Get results by device (recommended for IoT scalability)
    List<MLResult> findByDeviceId(String deviceId);

    // Optional: Get device results within time range
    List<MLResult> findByDeviceIdAndRecordedAtBetween(
            String deviceId,
            LocalDateTime start,
            LocalDateTime end
    );

    // Optional: Get latest result (useful for dashboard)
    List<MLResult> findTop1ByOrderByRecordedAtDesc();
}