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

    /* =====================================================
       LATEST READING
    ===================================================== */

    Optional<SensorReading> findFirstByOrderByTimestampDesc();

    /* =====================================================
       DATE RANGE (WITH PAGINATION)
    ===================================================== */

    Page<SensorReading> findByTimestampBetween(
            LocalDateTime start,
            LocalDateTime end,
            Pageable pageable
    );

    /* =====================================================
       DATE RANGE (ASCENDING - FOR CHARTS)
       Oldest → Newest
    ===================================================== */

    List<SensorReading> findByTimestampBetweenOrderByTimestampAsc(
            LocalDateTime start,
            LocalDateTime end
    );

    /* =====================================================
       DATE RANGE (DESCENDING - RECENT FIRST)
    ===================================================== */

    List<SensorReading> findByTimestampBetweenOrderByTimestampDesc(
            LocalDateTime start,
            LocalDateTime end
    );

    /* =====================================================
       ALERT DASHBOARD
       Sorted newest first
    ===================================================== */

    List<SensorReading> findByOverallStatusOrderByTimestampDesc(String overallStatus);

}