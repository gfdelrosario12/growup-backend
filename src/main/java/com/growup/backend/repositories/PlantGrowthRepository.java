package com.growup.backend.repositories;

import com.growup.backend.models.PlantGrowth;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlantGrowthRepository extends JpaRepository<PlantGrowth, Long> {

    /* =====================================================
       FIND LATEST GROWTH RECORD
    ===================================================== */

    Optional<PlantGrowth> findFirstByOrderByTimestampDesc();

    /* =====================================================
       FIND BY DATE RANGE (with pagination)
    ===================================================== */

    Page<PlantGrowth> findByTimestampBetween(
            LocalDateTime start,
            LocalDateTime end,
            Pageable pageable
    );

    /* =====================================================
       FIND BY DATE RANGE (without pagination - for quick queries)
    ===================================================== */

    List<PlantGrowth> findByTimestampBetweenOrderByTimestampDesc(
            LocalDateTime start,
            LocalDateTime end
    );

    /* =====================================================
       FIND BY DEVICE ID (with pagination)
    ===================================================== */

    Page<PlantGrowth> findByDeviceId(String deviceId, Pageable pageable);

    /* =====================================================
       FIND BY PLANT NAME (with pagination)
    ===================================================== */

    Page<PlantGrowth> findByPlantName(String plantName, Pageable pageable);

    /* =====================================================
       FIND BY SPECIES (with pagination)
    ===================================================== */

    Page<PlantGrowth> findBySpecies(String species, Pageable pageable);

    /* =====================================================
       FIND BY PLANT NAME (without pagination - for previous record lookup)
    ===================================================== */

    List<PlantGrowth> findByPlantNameOrderByTimestampDesc(String plantName);
}
