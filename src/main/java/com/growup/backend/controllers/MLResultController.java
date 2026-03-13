package com.growup.backend.controllers;

import com.growup.backend.models.MLResult;
import com.growup.backend.service.MLResultService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ml-results")
@CrossOrigin(origins = "*")
public class MLResultController {

    private final MLResultService service;

    public MLResultController(MLResultService service) {
        this.service = service;
    }

    /**
     * Save ML result from IoT device.
     * POST /api/ml-results
     */
    @PostMapping
    public ResponseEntity<?> saveResult(@RequestBody MLResult result) {
        try {
            if (result == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "MLResult body cannot be null"));
            }
            MLResult saved = service.save(result);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to save ML result: " + e.getMessage()));
        }
    }

    /**
     * Get history within time range.
     * Supports pagination.
     * GET /api/ml-results/history?start=2024-01-01T00:00:00&end=2024-01-31T23:59:59&page=0&size=50
     */
    @GetMapping("/history")
    public ResponseEntity<?> getHistory(
            @RequestParam String start,
            @RequestParam String end,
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
            Pageable pageable = PageRequest.of(page, size);

            Page<MLResult> results = service.getHistory(startDate, endDate, pageable);
            return ResponseEntity.ok(results);
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid date format. Use ISO format: yyyy-MM-ddTHH:mm:ss"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch history: " + e.getMessage()));
        }
    }

    /**
     * Get latest ML result.
     * Useful for live dashboard display.
     * GET /api/ml-results/latest
     */
    @GetMapping("/latest")
    public ResponseEntity<?> getLatest() {
        try {
            return service.getLatest()
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.noContent().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch latest result: " + e.getMessage()));
        }
    }

    /**
     * Get results by device.
     * Supports pagination.
     * GET /api/ml-results/device/{deviceId}?page=0&size=50
     */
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
            Pageable pageable = PageRequest.of(page, size);
            Page<MLResult> results = service.getByDevice(deviceId, pageable);
            return ResponseEntity.ok(results);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch device results: " + e.getMessage()));
        }
    }

    /**
     * Get device results within date range.
     * Supports pagination.
     * GET /api/ml-results/device/{deviceId}/history?start=2024-01-01T00:00:00&end=2024-01-31T23:59:59&page=0&size=50
     */
    @GetMapping("/device/{deviceId}/history")
    public ResponseEntity<?> getByDeviceAndDateRange(
            @PathVariable String deviceId,
            @RequestParam String start,
            @RequestParam String end,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        try {
            if (deviceId == null || deviceId.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Device ID cannot be null or empty"));
            }
            if (start == null || start.isBlank() || end == null || end.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Start and end parameters are required"));
            }

            LocalDateTime startDate = LocalDateTime.parse(start);
            LocalDateTime endDate = LocalDateTime.parse(end);
            Pageable pageable = PageRequest.of(page, size);

            Page<MLResult> results = service.getByDeviceAndDateRange(
                    deviceId,
                    startDate,
                    endDate,
                    pageable
            );
            return ResponseEntity.ok(results);
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid date format. Use ISO format: yyyy-MM-ddTHH:mm:ss"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to fetch device history: " + e.getMessage()));
        }
    }
}