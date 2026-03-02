package com.growup.backend.controllers;

import com.growup.backend.models.MLResult;
import com.growup.backend.service.MLResultService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/ml-results")
@CrossOrigin(origins = "*") // Adjust in production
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
    public ResponseEntity<MLResult> saveResult(
            @RequestBody MLResult result
    ) {
        MLResult saved = service.save(result);
        return ResponseEntity.ok(saved);
    }

    /**
     * Get history within time range.
     * GET /api/ml-results/history?start=...&end=...
     */
    @GetMapping("/history")
    public ResponseEntity<List<MLResult>> getHistory(
            @RequestParam String start,
            @RequestParam String end
    ) {
        LocalDateTime startDate = LocalDateTime.parse(start);
        LocalDateTime endDate = LocalDateTime.parse(end);

        List<MLResult> results = service.getHistory(startDate, endDate);
        return ResponseEntity.ok(results);
    }

    /**
     * Get latest ML result.
     * Useful for live dashboard display.
     * GET /api/ml-results/latest
     */
    @GetMapping("/latest")
    public ResponseEntity<MLResult> getLatest() {

        Optional<MLResult> latest = service.getLatest();

        return latest
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    /**
     * Get results by device.
     * GET /api/ml-results/device/{deviceId}
     */
    @GetMapping("/device/{deviceId}")
    public ResponseEntity<List<MLResult>> getByDevice(
            @PathVariable String deviceId
    ) {
        List<MLResult> results = service.getByDevice(deviceId);
        return ResponseEntity.ok(results);
    }

    /**
     * Get device results within date range.
     * GET /api/ml-results/device/{deviceId}/history?start=...&end=...
     */
    @GetMapping("/device/{deviceId}/history")
    public ResponseEntity<List<MLResult>> getByDeviceAndDateRange(
            @PathVariable String deviceId,
            @RequestParam String start,
            @RequestParam String end
    ) {
        LocalDateTime startDate = LocalDateTime.parse(start);
        LocalDateTime endDate = LocalDateTime.parse(end);

        List<MLResult> results =
                service.getByDeviceAndDateRange(deviceId, startDate, endDate);

        return ResponseEntity.ok(results);
    }
}