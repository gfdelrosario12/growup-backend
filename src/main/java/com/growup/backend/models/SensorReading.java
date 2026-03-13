package com.growup.backend.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sensor_readings")
public class SensorReading {

    /* =========================
       PRIMARY KEY
    ========================== */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* =========================
       USUAL SENSOR FIELDS
       (DO NOT REMOVE)
    ========================== */

    @Column(nullable = false)
    private Double waterTemp;      // °C

    @Column(nullable = false)
    private Double phLevel;        // pH

    private Double airTemp;        // °C
    private Double lightLevel;     // lux
    private Double humidity;       // %
    private Double airPressure;    // hPa

    /* =========================
       NEW AQUA SENSOR FIELDS
    ========================== */

    private Double dissolvedOxygen;   // mg/L
    private Double waterLevel;        // cm or %
    private Double waterFlow;         // L/min
    private Double ammonia;           // ppm

    @Column(nullable = false)
    private LocalDateTime timestamp;

    /* =========================
       BACKEND ANALYTICS FIELDS
    ========================== */

    private Double waterQualityScore;   // 0–100
    private String healthStatus;        // Excellent / Good / Warning / Critical

    /* Alerts */

    private Boolean phAlert;
    private Boolean temperatureAlert;
    private Boolean dissolvedOxygenAlert;
    private Boolean waterLevelAlert;
    private Boolean waterFlowAlert;
    private Boolean ammoniaAlert;

    /* System-wide status */

    private String overallStatus;       // NORMAL / ATTENTION / CRITICAL


    /* =========================
       CONSTRUCTORS
    ========================== */

    public SensorReading() {}

    public SensorReading(
            Double waterTemp,
            Double phLevel,
            Double airTemp,
            Double lightLevel,
            Double humidity,
            Double airPressure,
            Double dissolvedOxygen,
            Double waterLevel,
            Double waterFlow,
            Double ammonia,
            LocalDateTime timestamp
    ) {
        this.waterTemp = waterTemp;
        this.phLevel = phLevel;
        this.airTemp = airTemp;
        this.lightLevel = lightLevel;
        this.humidity = humidity;
        this.airPressure = airPressure;
        this.dissolvedOxygen = dissolvedOxygen;
        this.waterLevel = waterLevel;
        this.waterFlow = waterFlow;
        this.ammonia = ammonia;
        this.timestamp = timestamp;
    }

    /* =========================
       LIFECYCLE CALLBACKS
    ========================== */

    @PrePersist
    protected void onCreate() {
        if (this.timestamp == null) {
            this.timestamp = LocalDateTime.now();
        }
    }

    /* =========================
       GETTERS & SETTERS
    ========================== */

    public Long getId() {
        return id;
    }

    public Double getWaterTemp() {
        return waterTemp;
    }

    public void setWaterTemp(Double waterTemp) {
        this.waterTemp = waterTemp;
    }

    public Double getPhLevel() {
        return phLevel;
    }

    public void setPhLevel(Double phLevel) {
        this.phLevel = phLevel;
    }

    public Double getAirTemp() {
        return airTemp;
    }

    public void setAirTemp(Double airTemp) {
        this.airTemp = airTemp;
    }

    public Double getLightLevel() {
        return lightLevel;
    }

    public void setLightLevel(Double lightLevel) {
        this.lightLevel = lightLevel;
    }

    public Double getHumidity() {
        return humidity;
    }

    public void setHumidity(Double humidity) {
        this.humidity = humidity;
    }

    public Double getAirPressure() {
        return airPressure;
    }

    public void setAirPressure(Double airPressure) {
        this.airPressure = airPressure;
    }

    public Double getDissolvedOxygen() {
        return dissolvedOxygen;
    }

    public void setDissolvedOxygen(Double dissolvedOxygen) {
        this.dissolvedOxygen = dissolvedOxygen;
    }

    public Double getWaterLevel() {
        return waterLevel;
    }

    public void setWaterLevel(Double waterLevel) {
        this.waterLevel = waterLevel;
    }

    public Double getWaterFlow() {
        return waterFlow;
    }

    public void setWaterFlow(Double waterFlow) {
        this.waterFlow = waterFlow;
    }

    public Double getAmmonia() {
        return ammonia;
    }

    public void setAmmonia(Double ammonia) {
        this.ammonia = ammonia;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Double getWaterQualityScore() {
        return waterQualityScore;
    }

    public void setWaterQualityScore(Double waterQualityScore) {
        this.waterQualityScore = waterQualityScore;
    }

    public String getHealthStatus() {
        return healthStatus;
    }

    public void setHealthStatus(String healthStatus) {
        this.healthStatus = healthStatus;
    }

    public Boolean getPhAlert() {
        return phAlert;
    }

    public void setPhAlert(Boolean phAlert) {
        this.phAlert = phAlert;
    }

    public Boolean getTemperatureAlert() {
        return temperatureAlert;
    }

    public void setTemperatureAlert(Boolean temperatureAlert) {
        this.temperatureAlert = temperatureAlert;
    }

    public Boolean getDissolvedOxygenAlert() {
        return dissolvedOxygenAlert;
    }

    public void setDissolvedOxygenAlert(Boolean dissolvedOxygenAlert) {
        this.dissolvedOxygenAlert = dissolvedOxygenAlert;
    }

    public Boolean getWaterLevelAlert() {
        return waterLevelAlert;
    }

    public void setWaterLevelAlert(Boolean waterLevelAlert) {
        this.waterLevelAlert = waterLevelAlert;
    }

    public Boolean getWaterFlowAlert() {
        return waterFlowAlert;
    }

    public void setWaterFlowAlert(Boolean waterFlowAlert) {
        this.waterFlowAlert = waterFlowAlert;
    }

    public Boolean getAmmoniaAlert() {
        return ammoniaAlert;
    }

    public void setAmmoniaAlert(Boolean ammoniaAlert) {
        this.ammoniaAlert = ammoniaAlert;
    }

    public String getOverallStatus() {
        return overallStatus;
    }

    public void setOverallStatus(String overallStatus) {
        this.overallStatus = overallStatus;
    }
}