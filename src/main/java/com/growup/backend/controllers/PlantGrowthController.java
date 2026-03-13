package com.growup.backend.controllers;

import com.growup.backend.models.PlantGrowth;
import com.growup.backend.service.PlantGrowthService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/plant-growth")
@CrossOrigin(origins = "*")
public class PlantGrowthController {

    private final PlantGrowthService service;

    public PlantGrowthController(PlantGrowthService service) {
        this.service = service;
    }

    /* =====================================================
       SAVE NEW GROWTH RECORD
       (IoT Device POST / ML Model POST)
    ===================================================== */

    @PostMapping
    public ResponseEntity<?> save(@RequestBody PlantGrowth growth) {
        try {
            if (growth == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "PlantGrowth body cannot be null"));
            }
            PlantGrowth saved = service.save(growth);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to save plant growth record: " + e.getMessage()));
        }
    }

    /* =====================================================
       GET ALL GROWTH RECORDS
    ===================================================== */

    @GetMapping
    public ResponseEntity<?> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        try {
            if (page < 0 || size <= 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Page must be >= 0 and size must be > 0"));
            }
            Pageable pageable = PageRequest.of(page, size);
            Page<PlantGrowth> results = service.getAll(pageable);
            return ResponseEntity.ok(results);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch all growth records: " + e.getMessage()));
        }
    }

    /* =====================================================
       GET LATEST GROWTH RECORD
    ===================================================== */

    @GetMapping("/latest")
    public ResponseEntity<?> getLatest() {
        try {
            return service.getLatest()
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.noContent().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch latest growth record: " + e.getMessage()));
        }
    }

    /* =====================================================
       GET LAST 7 DAYS (Weekly Chart)
    ===================================================== */

    @GetMapping("/last-7d")
    public ResponseEntity<?> getLast7Days() {
        try {
            List<PlantGrowth> results = service.getLast7Days();
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch last 7 days data: " + e.getMessage()));
        }
    }

    /* =====================================================
       GET LAST 14 DAYS (Bi-weekly Chart)
    ===================================================== */

    @GetMapping("/last-14d")
    public ResponseEntity<?> getLast14Days() {
        try {
            List<PlantGrowth> results = service.getLast14Days();
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch last 14 days data: " + e.getMessage()));
        }
    }

    /* =====================================================
       GET BY DATE RANGE
       Example:
       /range?start=2026-03-01T00:00:00&end=2026-03-07T23:59:59
    ===================================================== */

    @GetMapping("/range")
    public ResponseEntity<?> getByRange(
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        try {
            if (start == null || start.isBlank() || end == null || end.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Start and end parameters are required"));
            }

            LocalDateTime startDate = LocalDateTime.parse(start);
            LocalDateTime endDate = LocalDateTime.parse(end);

            if (page < 0 || size <= 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Page must be >= 0 and size must be > 0"));
            }

            Pageable pageable = PageRequest.of(page, size);
            Page<PlantGrowth> results = service.getByDateRange(startDate, endDate, pageable);
            return ResponseEntity.ok(results);
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid date format. Use ISO format: yyyy-MM-ddTHH:mm:ss"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch growth records by date range: " + e.getMessage()));
        }
    }

    /* =====================================================
       GET BY DEVICE ID
    ===================================================== */

    @GetMapping("/device/{deviceId}")
    public ResponseEntity<?> getByDevice(
            @PathVariable String deviceId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        try {
            if (deviceId == null || deviceId.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Device ID cannot be null or empty"));
            }
            if (page < 0 || size <= 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Page must be >= 0 and size must be > 0"));
            }
            Pageable pageable = PageRequest.of(page, size);
            Page<PlantGrowth> results = service.getByDeviceId(deviceId, pageable);
            return ResponseEntity.ok(results);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch growth records by device: " + e.getMessage()));
        }
    }

    /* =====================================================
       GET BY PLANT NAME
    ===================================================== */

    @GetMapping("/plant/{plantName}")
    public ResponseEntity<?> getByPlantName(
            @PathVariable String plantName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        try {
            if (plantName == null || plantName.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Plant name cannot be null or empty"));
            }
            if (page < 0 || size <= 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Page must be >= 0 and size must be > 0"));
            }
            Pageable pageable = PageRequest.of(page, size);
            Page<PlantGrowth> results = service.getByPlantName(plantName, pageable);
            return ResponseEntity.ok(results);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch growth records by plant name: " + e.getMessage()));
        }
    }

    /* =====================================================
       GET BY SPECIES
    ===================================================== */

    @GetMapping("/species/{species}")
    public ResponseEntity<?> getBySpecies(
            @PathVariable String species,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        try {
            if (species == null || species.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Species cannot be null or empty"));
            }
            if (page < 0 || size <= 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Page must be >= 0 and size must be > 0"));
            }
            Pageable pageable = PageRequest.of(page, size);
            Page<PlantGrowth> results = service.getBySpecies(species, pageable);
            return ResponseEntity.ok(results);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch growth records by species: " + e.getMessage()));
        }
    }
}
