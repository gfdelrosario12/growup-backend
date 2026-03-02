package com.growup.backend.controllers;

import com.growup.backend.service.MqttService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/system")
@CrossOrigin
public class ModeController {

    private final MqttService mqttService;

    public ModeController(MqttService mqttService) {
        this.mqttService = mqttService;
    }

    @PostMapping("/mode/{mode}")
    public ResponseEntity<?> changeMode(
            @PathVariable String mode
    ) throws Exception {

        String topic = "growup/system/mode";

        // mode = AUTO or MANUAL
        mqttService.publish(topic, mode.toUpperCase());

        return ResponseEntity.ok("System mode updated to " + mode);
    }
}