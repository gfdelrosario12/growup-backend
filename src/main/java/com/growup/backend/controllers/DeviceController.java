package com.growup.backend.controllers;

import com.growup.backend.models.DeviceControlRequest;
import com.growup.backend.service.MqttService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/devices")
@CrossOrigin
public class DeviceController {

    private final MqttService mqttService;

    public DeviceController(MqttService mqttService) {
        this.mqttService = mqttService;
    }

    @PostMapping("/{deviceId}/control")
    public ResponseEntity<Map<String, String>> controlDevice(
            @PathVariable String deviceId,
            @RequestBody DeviceControlRequest request
    ) {
        try {
            if (deviceId == null || deviceId.isBlank() || request == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Invalid device ID or request"));
            }
            String topic = "growup/device/" + deviceId + "/control";
            String payload = request.getAction() + ":" + request.getValue();
            mqttService.publish(topic, payload);
            return ResponseEntity.ok(Map.of("status", "Device control sent successfully"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to send device control: " + e.getMessage()));
        }
    }
}