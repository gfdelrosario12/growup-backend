package com.growup.backend.controllers;

import com.growup.backend.models.SensorReading;
import com.growup.backend.service.SensorReadingService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/sensor-readings")
@CrossOrigin(origins = "*")
public class SensorReadingController {

    private final SensorReadingService service;

    public SensorReadingController(SensorReadingService service) {
        this.service = service;
    }

    /* =====================================================
       SAVE NEW SENSOR READING
       (IoT Device POST)
       Request body includes: waterTemp, phLevel, airTemp, lightLevel,
       humidity, airPressure, waterLevel, waterFlow, timestamp
    ===================================================== */

    @PostMapping
    public ResponseEntity<?> save(@RequestBody SensorReading reading) {
        try {
            if (reading == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "SensorReading body cannot be null"));
            }
            SensorReading saved = service.save(reading);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to save sensor reading: " + e.getMessage()));
        }
    }

    /* =====================================================
       GET ALL READINGS (with pagination)
       Includes humidity in response data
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
            Page<SensorReading> results = service.getAll(pageable);
            return ResponseEntity.ok(results);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch all sensor readings: " + e.getMessage()));
        }
    }

    /* =====================================================
       GET LATEST READING (Dashboard Live Poll)
       Includes humidity for current environment conditions
    ===================================================== */

    @GetMapping("/latest")
    public ResponseEntity<?> getLatest() {
        try {
            return service.getLatest()
                    .map(reading -> ResponseEntity
                            .ok()
                            .cacheControl(CacheControl.maxAge(30, TimeUnit.SECONDS))
                            .body((Object) reading))
                    .orElse(ResponseEntity.noContent().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch latest sensor reading: " + e.getMessage()));
        }
    }

    /* =====================================================
       GET LAST 24 HOURS
       (For Charts / Analytics)
       Returns data sorted by timestamp ascending (oldest first)
       Uses latest DB timestamp as reference point
       Includes humidity trends
    ===================================================== */

    @GetMapping("/last-24h")
    public ResponseEntity<?> getLast24Hours() {
        try {
            List<SensorReading> results = service.getLast24Hours();

            if (results == null || results.isEmpty()) {
                return ResponseEntity.ok(Map.of(
                        "message", "No sensor readings found in the last 24 hours",
                        "timeRange", "24 hours (relative to latest timestamp in database)",
                        "data", List.of(),
                        "count", 0
                ));
            }

            return ResponseEntity.ok(Map.of(
                    "message", "Successfully fetched last 24 hours data",
                    "timeRange", "24 hours (relative to latest timestamp in database)",
                    "data", results,
                    "count", results.size(),
                    "earliestTimestamp", results.get(0).getTimestamp(),
                    "latestTimestamp", results.get(results.size() - 1).getTimestamp(),
                    "humidityIncluded", true
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch last 24 hours data: " + e.getMessage()));
        }
    }

    /* =====================================================
       GET LAST 7 DAYS
       (For Weekly Analytics)
       Includes humidity trends over one week
    ===================================================== */

    @GetMapping("/last-7d")
    public ResponseEntity<?> getLast7Days() {
        try {
            List<SensorReading> results = service.getLast7Days();

            if (results == null || results.isEmpty()) {
                return ResponseEntity.ok(Map.of(
                        "message", "No sensor readings found in the last 7 days",
                        "timeRange", "7 days (relative to latest timestamp in database)",
                        "data", List.of(),
                        "count", 0
                ));
            }

            return ResponseEntity.ok(Map.of(
                    "message", "Successfully fetched last 7 days data",
                    "timeRange", "7 days (relative to latest timestamp in database)",
                    "data", results,
                    "count", results.size(),
                    "earliestTimestamp", results.get(0).getTimestamp(),
                    "latestTimestamp", results.get(results.size() - 1).getTimestamp(),
                    "humidityIncluded", true
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch last 7 days data: " + e.getMessage()));
        }
    }

    /* =====================================================
       GET LAST 30 DAYS
       (For Monthly Analytics)
       Includes humidity trends over one month
    ===================================================== */

    @GetMapping("/last-30d")
    public ResponseEntity<?> getLast30Days() {
        try {
            List<SensorReading> results = service.getLast30Days();

            if (results == null || results.isEmpty()) {
                return ResponseEntity.ok(Map.of(
                        "message", "No sensor readings found in the last 30 days",
                        "timeRange", "30 days (relative to latest timestamp in database)",
                        "data", List.of(),
                        "count", 0
                ));
            }

            return ResponseEntity.ok(Map.of(
                    "message", "Successfully fetched last 30 days data",
                    "timeRange", "30 days (relative to latest timestamp in database)",
                    "data", results,
                    "count", results.size(),
                    "earliestTimestamp", results.get(0).getTimestamp(),
                    "latestTimestamp", results.get(results.size() - 1).getTimestamp(),
                    "humidityIncluded", true
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch last 30 days data: " + e.getMessage()));
        }
    }

    /* =====================================================
       GET LAST N HOURS (Generic)
       Example: /last-hours?hours=12
       Includes humidity data for specified time window
    ===================================================== */

    @GetMapping("/last-hours")
    public ResponseEntity<?> getLastNHours(
            @RequestParam(required = false) Integer hours
    ) {
        try {
            if (hours == null || hours <= 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Hours parameter must be greater than 0"));
            }

            List<SensorReading> results = service.getLastNHours(hours);

            if (results == null || results.isEmpty()) {
                return ResponseEntity.ok(Map.of(
                        "message", "No sensor readings found in the last " + hours + " hours",
                        "timeRange", hours + " hours (relative to latest timestamp in database)",
                        "data", List.of(),
                        "count", 0
                ));
            }

            return ResponseEntity.ok(Map.of(
                    "message", "Successfully fetched last " + hours + " hours data",
                    "timeRange", hours + " hours (relative to latest timestamp in database)",
                    "data", results,
                    "count", results.size(),
                    "earliestTimestamp", results.get(0).getTimestamp(),
                    "latestTimestamp", results.get(results.size() - 1).getTimestamp(),
                    "humidityIncluded", true
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch last N hours data: " + e.getMessage()));
        }
    }

    /* =====================================================
       GET BY DATE RANGE (with pagination)
       Example:
       /range?start=2026-03-01T00:00:00&end=2026-03-02T23:59:59&page=0&size=50

       Returns data sorted by timestamp ascending (oldest first)
       Includes humidity for date range analysis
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
                        .body(Map.of("error", "Start and end parameters are required (format: YYYY-MM-DDTHH:MM:SS)"));
            }

            LocalDateTime startDate;
            LocalDateTime endDate;

            try {
                startDate = LocalDateTime.parse(start);
                endDate = LocalDateTime.parse(end);
            } catch (DateTimeParseException e) {
                return ResponseEntity.badRequest()
                        .body(Map.of(
                                "error", "Invalid date format. Use ISO format: YYYY-MM-DDTHH:MM:SS",
                                "example", "2026-03-01T00:00:00"
                        ));
            }

            if (startDate.isAfter(endDate)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Start date must be before end date"));
            }

            if (page < 0 || size <= 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Page must be >= 0 and size must be > 0"));
            }

            Pageable pageable = PageRequest.of(page, size);
            Page<SensorReading> results = service.getByDateRange(startDate, endDate, pageable);

            if (results.isEmpty()) {
                return ResponseEntity.ok(Map.of(
                        "message", "No sensor readings found in the specified date range",
                        "startDate", start,
                        "endDate", end,
                        "data", List.of(),
                        "totalElements", 0,
                        "totalPages", 0
                ));
            }

            return ResponseEntity.ok(Map.of(
                    "message", "Successfully fetched sensor readings for date range",
                    "startDate", start,
                    "endDate", end,
                    "data", results.getContent(),
                    "totalElements", results.getTotalElements(),
                    "totalPages", results.getTotalPages(),
                    "currentPage", page,
                    "pageSize", size,
                    "humidityIncluded", true
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch sensor readings by date range: " + e.getMessage()));
        }
    }

    /* =====================================================
       GET BY ALERT STATUS
       (For Alert Dashboard)
       Includes humidity alerts in response
    ===================================================== */

    @GetMapping("/alerts")
    public ResponseEntity<?> getByAlertStatus(
            @RequestParam(required = false) String status
    ) {
        try {
            if (status == null || status.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Status parameter is required (NORMAL, ATTENTION, CRITICAL)"));
            }

            if (!status.matches("NORMAL|ATTENTION|CRITICAL")) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Invalid status. Use NORMAL, ATTENTION, or CRITICAL"));
            }

            List<SensorReading> results = service.getByAlertStatus(status);

            if (results == null || results.isEmpty()) {
                return ResponseEntity.ok(Map.of(
                        "message", "No sensor readings found with status: " + status,
                        "status", status,
                        "data", List.of(),
                        "count", 0
                ));
            }

            return ResponseEntity.ok(Map.of(
                    "message", "Successfully fetched readings by alert status",
                    "status", status,
                    "data", results,
                    "count", results.size(),
                    "alertsTracked", new String[]{"phAlert", "temperatureAlert", "humidityAlert", "waterLevelAlert", "waterFlowAlert"}
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch readings by alert status: " + e.getMessage()));
        }
    }
}

