package com.growup.backend.repositories;

import com.growup.backend.models.SensorReading;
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

    Optional<SensorReading> findTopByOrderByTimestampDesc();


    /* =========================
       CUSTOM RANGE
    ========================== */

    List<SensorReading> findByTimestampBetween(
            LocalDateTime start,
            LocalDateTime end
    );


    /* =========================
       LAST 24 HOURS SUPPORT
    ========================== */

    List<SensorReading> findByTimestampAfter(
            LocalDateTime time
    );


    /* =========================
       SORTED HISTORY (Charts)
    ========================== */

    List<SensorReading> findAllByOrderByTimestampAsc();


    /* =========================
       EXPORT SUPPORT
    ========================== */

    List<SensorReading> findAllByOrderByTimestampDesc();


    /* =========================
       ALERT DASHBOARD SUPPORT
    ========================== */

    List<SensorReading> findByOverallStatus(String overallStatus);
}