package com.growup.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.HealthComponent;
import org.springframework.boot.actuate.health.HealthEndpoint;
import org.springframework.boot.actuate.health.Status;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
@CrossOrigin(origins = "*")
public class HealthController {

    private final HealthEndpoint healthEndpoint;

    @Autowired
    public HealthController(HealthEndpoint healthEndpoint) {
        this.healthEndpoint = healthEndpoint;
    }

    /* =====================================================
       BASIC HEALTH CHECK
    ===================================================== */
    @GetMapping
    public ResponseEntity<?> health() {
        try {
            HealthComponent hc = healthEndpoint.health();
            Status status = hc.getStatus();

            Map<String, Object> response = Map.of(
                    "status", status.getCode(),
                    "timestamp", LocalDateTime.now(),
                    "message", "System is " + status.getCode().toLowerCase()
            );

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return buildErrorResponse(e);
        }
    }

    /* =====================================================
       DETAILED HEALTH CHECK
    ===================================================== */
    @GetMapping("/detailed")
    public ResponseEntity<?> detailedHealth() {
        try {
            HealthComponent hc = healthEndpoint.health();

            Map<String, Object> response = new HashMap<>();
            response.put("status", hc.getStatus().getCode());
            response.put("timestamp", LocalDateTime.now());
            response.put("details", hc);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return buildErrorResponse(e);
        }
    }

    /* =====================================================
       LIVENESS PROBE
    ===================================================== */
    @GetMapping("/live")
    public ResponseEntity<?> liveness() {
        return ResponseEntity.ok(
                Map.of(
                        "status", "UP",
                        "timestamp", LocalDateTime.now()
                )
        );
    }

    /* =====================================================
       READINESS PROBE
    ===================================================== */
    @GetMapping("/ready")
    public ResponseEntity<?> readiness() {
        try {
            HealthComponent hc = healthEndpoint.health();
            String statusCode = hc.getStatus().getCode();

            if ("UP".equalsIgnoreCase(statusCode)) {
                return ResponseEntity.ok(
                        Map.of(
                                "status", "UP",
                                "timestamp", LocalDateTime.now(),
                                "message", "Application is ready to accept traffic"
                        )
                );
            } else {
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(
                        Map.of(
                                "status", statusCode,
                                "timestamp", LocalDateTime.now(),
                                "message", "Application is not ready"
                        )
                );
            }
        } catch (Exception e) {
            return buildErrorResponse(e);
        }
    }

    /* =====================================================
       Helper: Build consistent error response
    ===================================================== */
    private ResponseEntity<Map<String, Object>> buildErrorResponse(Exception e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(
                Map.of(
                        "status", "DOWN",
                        "timestamp", LocalDateTime.now(),
                        "error", e.getMessage()
                )
        );
    }
}