package com.growup.backend.controllers;

import com.growup.backend.models.SensorReading;
import com.growup.backend.service.SensorReadingService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/sensor-readings")
@CrossOrigin(origins = "*") // adjust for production
public class SensorReadingController {

    private final SensorReadingService service;

    public SensorReadingController(SensorReadingService service) {
        this.service = service;
    }

    /* =====================================================
       SAVE NEW SENSOR READING
       (IoT Device POST)
    ===================================================== */

    @PostMapping
    public SensorReading save(@RequestBody SensorReading reading) {
        return service.save(reading);
    }

    /* =====================================================
       GET ALL READINGS
    ===================================================== */

    @GetMapping
    public List<SensorReading> getAll() {
        return service.getAll();
    }

    /* =====================================================
       GET LATEST READING (Dashboard Live Poll)
    ===================================================== */

    @GetMapping("/latest")
    public SensorReading getLatest() {
        return service.getLatest();
    }

    /* =====================================================
       GET LAST 24 HOURS
       (For Charts / Analytics)
    ===================================================== */

    @GetMapping("/last-24h")
    public List<SensorReading> getLast24Hours() {
        return service.getLast24Hours();
    }

    /* =====================================================
       GET BY DATE RANGE
       Example:
       /range?start=2026-03-01T00:00:00&end=2026-03-02T23:59:59
    ===================================================== */

    @GetMapping("/range")
    public List<SensorReading> getByRange(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime start,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime end
    ) {
        return service.getByDateRange(start, end);
    }
}