package com.growup.backend.controllers;

import com.growup.backend.service.MqttService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/system")
@CrossOrigin
public class ModeController {

    private final MqttService mqttService;

    public ModeController(MqttService mqttService) {
        this.mqttService = mqttService;
    }

    @PostMapping("/mode/{mode}")
    public ResponseEntity<Map<String, String>> changeMode(@PathVariable String mode) {
        try {
            String validMode = mode.toUpperCase();
            if (!validMode.matches("AUTO|MANUAL")) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Invalid mode. Use AUTO or MANUAL"));
            }
            mqttService.publish("growup/system/mode", validMode);
            return ResponseEntity.ok(Map.of("status", "System mode updated to " + validMode));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to update system mode: " + e.getMessage()));
        }
    }
}