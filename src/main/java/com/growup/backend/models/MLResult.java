package com.growup.backend.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "ml_results",
        indexes = {
                @Index(name = "idx_ml_recorded_at", columnList = "recordedAt"),
                @Index(name = "idx_ml_device_id", columnList = "deviceId")
        }
)
public class MLResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Optional but recommended for multi-device support
    private String deviceId;

    private String detectedSpecies;

    private float healthPercent;

    private float currentHeight;

    private int leafCount;

    @Column(nullable = false)
    private LocalDateTime recordedAt;

    // Automatically set timestamp before saving
    @PrePersist
    public void prePersist() {
        this.recordedAt = LocalDateTime.now();
    }

    // ========================
    // Getters and Setters
    // ========================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getDetectedSpecies() {
        return detectedSpecies;
    }

    public void setDetectedSpecies(String detectedSpecies) {
        this.detectedSpecies = detectedSpecies;
    }

    public float getHealthPercent() {
        return healthPercent;
    }

    public void setHealthPercent(float healthPercent) {
        this.healthPercent = healthPercent;
    }

    public float getCurrentHeight() {
        return currentHeight;
    }

    public void setCurrentHeight(float currentHeight) {
        this.currentHeight = currentHeight;
    }

    public int getLeafCount() {
        return leafCount;
    }

    public void setLeafCount(int leafCount) {
        this.leafCount = leafCount;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }
}