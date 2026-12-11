package com.agroquantumledger.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "harvests")
public class Harvest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "crop_id", nullable = false)
    private Crop crop;

    @Column(unique = true)
    private String batchNumber;

    @Column (columnDefinition= "datetime")
    private LocalDate harvestDate;
    private Double quantityKg;
    private String qualityGrade;
    private String qualityCertificatePath;
    private String harvestImagePath;
    private String storageDetails;
    private String storageLocation;

    @Column(length = 500)
    private String qrCodeImagePath;

    @CreationTimestamp
    @Column (columnDefinition= "datetime")
    private LocalDateTime createdAt;

    public Harvest() {
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final Harvest h = new Harvest();
        public Builder crop(Crop v) { h.crop = v; return this; }
        public Builder batchNumber(String v) { h.batchNumber = v; return this; }
        public Builder harvestDate(LocalDate v) { h.harvestDate = v; return this; }
        public Builder quantityKg(Double v) { h.quantityKg = v; return this; }
        public Builder qualityGrade(String v) { h.qualityGrade = v; return this; }
        public Builder qualityCertificatePath(String v) { h.qualityCertificatePath = v; return this; }
        public Builder harvestImagePath(String v) { h.harvestImagePath = v; return this; }
        public Builder storageDetails(String v) { h.storageDetails = v; return this; }
        public Builder storageLocation(String v) { h.storageLocation = v; return this; }
        public Builder qrCodeImagePath(String v) { h.qrCodeImagePath = v; return this; }
        public Harvest build() { return h; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Crop getCrop() { return crop; }
    public void setCrop(Crop crop) { this.crop = crop; }
    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }
    public LocalDate getHarvestDate() { return harvestDate; }
    public void setHarvestDate(LocalDate harvestDate) { this.harvestDate = harvestDate; }
    public Double getQuantityKg() { return quantityKg; }
    public void setQuantityKg(Double quantityKg) { this.quantityKg = quantityKg; }
    public String getQualityGrade() { return qualityGrade; }
    public void setQualityGrade(String qualityGrade) { this.qualityGrade = qualityGrade; }
    public String getQualityCertificatePath() { return qualityCertificatePath; }
    public void setQualityCertificatePath(String qualityCertificatePath) { this.qualityCertificatePath = qualityCertificatePath; }
    public String getHarvestImagePath() { return harvestImagePath; }
    public void setHarvestImagePath(String harvestImagePath) { this.harvestImagePath = harvestImagePath; }
    public String getStorageDetails() { return storageDetails; }
    public void setStorageDetails(String storageDetails) { this.storageDetails = storageDetails; }
    public String getStorageLocation() { return storageLocation; }
    public void setStorageLocation(String storageLocation) { this.storageLocation = storageLocation; }
    public String getQrCodeImagePath() { return qrCodeImagePath; }
    public void setQrCodeImagePath(String qrCodeImagePath) { this.qrCodeImagePath = qrCodeImagePath; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
