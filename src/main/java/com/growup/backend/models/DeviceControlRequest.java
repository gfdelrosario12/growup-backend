package com.growup.backend.models;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DeviceControlRequest {

    @NotBlank
    private String action;   // ON / OFF

    private String value;    // optional (future use)
}