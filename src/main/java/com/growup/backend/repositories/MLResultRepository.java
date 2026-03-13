package com.growup.backend.repositories;

import com.growup.backend.models.MLResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface MLResultRepository extends JpaRepository<MLResult, Long> {

    // Get results within a time range with pagination
    Page<MLResult> findByRecordedAtBetween(
            LocalDateTime start,
            LocalDateTime end,
            Pageable pageable
    );

    // Get results by device with pagination
    Page<MLResult> findByDeviceId(String deviceId, Pageable pageable);

    // Get device results within time range with pagination
    Page<MLResult> findByDeviceIdAndRecordedAtBetween(
            String deviceId,
            LocalDateTime start,
            LocalDateTime end,
            Pageable pageable
    );

    // Get latest result
    Optional<MLResult> findFirstByOrderByRecordedAtDesc();
}