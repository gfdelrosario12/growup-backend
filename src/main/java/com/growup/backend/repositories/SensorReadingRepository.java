package com.growup.backend.repositories;

import com.growup.backend.models.SensorReading;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SensorReadingRepository extends JpaRepository<SensorReading, Long> {

    /* =========================
       LATEST READING
    ========================== */

    Optional<SensorReading> findFirstByOrderByTimestampDesc();

    /* =========================
       CUSTOM RANGE (with pagination)
    ========================== */

    Page<SensorReading> findByTimestampBetween(
            LocalDateTime start,
            LocalDateTime end,
            Pageable pageable
    );

    /* =========================
       CUSTOM RANGE (without pagination)
       SORTED ASCENDING for time-series charts (oldest first)
    ========================== */

    List<SensorReading> findByTimestampBetweenOrderByTimestampAsc(
            LocalDateTime start,
            LocalDateTime end
    );

    /* =========================
       CUSTOM RANGE - DESCENDING ORDER
       For recent-first queries
    ========================== */

    List<SensorReading> findByTimestampBetweenOrderByTimestampDesc(
            LocalDateTime start,
            LocalDateTime end
    );


    /* =========================
       ALERT DASHBOARD SUPPORT
    ========================== */

    List<SensorReading> findByOverallStatus(String overallStatus);
}