package com.growup.backend.controllers;

import com.growup.backend.models.DeviceControlRequest;
import com.growup.backend.service.MqttService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/devices")
@CrossOrigin
public class DeviceController {

    private final MqttService mqttService;

    public DeviceController(MqttService mqttService) {
        this.mqttService = mqttService;
    }

    @PostMapping("/{deviceId}/control")
    public ResponseEntity<?> controlDevice(
            @PathVariable String deviceId,
            @RequestBody DeviceControlRequest request
    ) throws Exception {

        String topic = "growup/device/" + deviceId + "/control";

        String payload = request.getAction() + ":" + request.getValue();

        mqttService.publish(topic, payload);

        return ResponseEntity.ok("Device control sent");
    }
}