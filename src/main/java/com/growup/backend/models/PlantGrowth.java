package com.growup.backend.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "plant_growth")
public class PlantGrowth {

    /* =========================
       PRIMARY KEY
    ========================== */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* =========================
       PLANT IDENTIFICATION
    ========================== */

    private String deviceId;           // Which growing system
    private String plantName;          // e.g., "Kale #1", "Lettuce A"
    private String species;            // e.g., "Kale", "Lettuce", "Basil"

    /* =========================
       GROWTH METRICS
    ========================== */

    @Column(nullable = false)
    private Double height;             // cm

    @Column(nullable = false)
    private Integer leafCount;         // number of leaves

    @Column(nullable = false)
    private Double healthPercent;      // 0-100%

    /* =========================
       OPTIONAL METRICS
    ========================== */

    private Double stemDiameter;       // mm
    private String growthStage;        // Seedling / Vegetative / Mature
    private String visualHealth;       // Healthy / Yellowing / Wilting

    @Column(nullable = false)
    private LocalDateTime timestamp;

    /* =========================
       ANALYTICS
    ========================== */

    private Double growthRate;         // cm/day
    private Boolean stunted;           // Growth below expected
    private Boolean diseased;          // Visual disease indicators

    /* =========================
       CONSTRUCTORS
    ========================== */

    public PlantGrowth() {}

    public PlantGrowth(
            String deviceId,
            String plantName,
            String species,
            Double height,
            Integer leafCount,
            Double healthPercent,
            LocalDateTime timestamp
    ) {
        this.deviceId = deviceId;
        this.plantName = plantName;
        this.species = species;
        this.height = height;
        this.leafCount = leafCount;
        this.healthPercent = healthPercent;
        this.timestamp = timestamp;
    }

    /* =========================
       GETTERS & SETTERS
    ========================== */

    public Long getId() {
        return id;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getPlantName() {
        return plantName;
    }

    public void setPlantName(String plantName) {
        this.plantName = plantName;
    }

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public Double getHeight() {
        return height;
    }

    public void setHeight(Double height) {
        this.height = height;
    }

    public Integer getLeafCount() {
        return leafCount;
    }

    public void setLeafCount(Integer leafCount) {
        this.leafCount = leafCount;
    }

    public Double getHealthPercent() {
        return healthPercent;
    }

    public void setHealthPercent(Double healthPercent) {
        this.healthPercent = healthPercent;
    }

    public Double getStemDiameter() {
        return stemDiameter;
    }

    public void setStemDiameter(Double stemDiameter) {
        this.stemDiameter = stemDiameter;
    }

    public String getGrowthStage() {
        return growthStage;
    }

    public void setGrowthStage(String growthStage) {
        this.growthStage = growthStage;
    }

    public String getVisualHealth() {
        return visualHealth;
    }

    public void setVisualHealth(String visualHealth) {
        this.visualHealth = visualHealth;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Double getGrowthRate() {
        return growthRate;
    }

    public void setGrowthRate(Double growthRate) {
        this.growthRate = growthRate;
    }

    public Boolean getStunted() {
        return stunted;
    }

    public void setStunted(Boolean stunted) {
        this.stunted = stunted;
    }

    public Boolean getDiseased() {
        return diseased;
    }

    public void setDiseased(Boolean diseased) {
        this.diseased = diseased;
    }
}
