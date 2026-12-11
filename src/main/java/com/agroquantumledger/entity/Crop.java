package com.agroquantumledger.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "crops")
public class Crop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "farm_id", nullable = false)
    private Farm farm;

    private String cropName;
    private String cropVariety;
    private String seedType;
    private String seedSource;
    @Column (columnDefinition= "datetime")
    private LocalDate sowingDate;
    @Column (columnDefinition= "datetime")
    private LocalDate expectedHarvestDate;
    private String fertilizerDetails;
    private String pesticideDetails;
    private String irrigationDetails;
    private String cultivationMethod;

    @CreationTimestamp
    @Column (columnDefinition= "datetime")
    private LocalDateTime createdAt;

    public Crop() {
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final Crop c = new Crop();
        public Builder farm(Farm v) { c.farm = v; return this; }
        public Builder cropName(String v) { c.cropName = v; return this; }
        public Builder cropVariety(String v) { c.cropVariety = v; return this; }
        public Builder seedType(String v) { c.seedType = v; return this; }
        public Builder seedSource(String v) { c.seedSource = v; return this; }
        public Builder sowingDate(LocalDate v) { c.sowingDate = v; return this; }
        public Builder expectedHarvestDate(LocalDate v) { c.expectedHarvestDate = v; return this; }
        public Builder fertilizerDetails(String v) { c.fertilizerDetails = v; return this; }
        public Builder pesticideDetails(String v) { c.pesticideDetails = v; return this; }
        public Builder irrigationDetails(String v) { c.irrigationDetails = v; return this; }
        public Builder cultivationMethod(String v) { c.cultivationMethod = v; return this; }
        public Crop build() { return c; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Farm getFarm() { return farm; }
    public void setFarm(Farm farm) { this.farm = farm; }
    public String getCropName() { return cropName; }
    public void setCropName(String cropName) { this.cropName = cropName; }
    public String getCropVariety() { return cropVariety; }
    public void setCropVariety(String cropVariety) { this.cropVariety = cropVariety; }
    public String getSeedType() { return seedType; }
    public void setSeedType(String seedType) { this.seedType = seedType; }
    public String getSeedSource() { return seedSource; }
    public void setSeedSource(String seedSource) { this.seedSource = seedSource; }
    public LocalDate getSowingDate() { return sowingDate; }
    public void setSowingDate(LocalDate sowingDate) { this.sowingDate = sowingDate; }
    public LocalDate getExpectedHarvestDate() { return expectedHarvestDate; }
    public void setExpectedHarvestDate(LocalDate expectedHarvestDate) { this.expectedHarvestDate = expectedHarvestDate; }
    public String getFertilizerDetails() { return fertilizerDetails; }
    public void setFertilizerDetails(String fertilizerDetails) { this.fertilizerDetails = fertilizerDetails; }
    public String getPesticideDetails() { return pesticideDetails; }
    public void setPesticideDetails(String pesticideDetails) { this.pesticideDetails = pesticideDetails; }
    public String getIrrigationDetails() { return irrigationDetails; }
    public void setIrrigationDetails(String irrigationDetails) { this.irrigationDetails = irrigationDetails; }
    public String getCultivationMethod() { return cultivationMethod; }
    public void setCultivationMethod(String cultivationMethod) { this.cultivationMethod = cultivationMethod; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
