package com.agroquantumledger.dto;

import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

public class HarvestDto {

    @NotNull(message = "Crop is required")
    private Long cropId;

    private LocalDate harvestDate;
    private Double quantityKg;
    private String qualityGrade;
    private String storageDetails;
    private String storageLocation;

    private MultipartFile qualityCertificate;
    private MultipartFile harvestImage;

    public Long getCropId() { return cropId; }
    public void setCropId(Long cropId) { this.cropId = cropId; }
    public LocalDate getHarvestDate() { return harvestDate; }
    public void setHarvestDate(LocalDate harvestDate) { this.harvestDate = harvestDate; }
    public Double getQuantityKg() { return quantityKg; }
    public void setQuantityKg(Double quantityKg) { this.quantityKg = quantityKg; }
    public String getQualityGrade() { return qualityGrade; }
    public void setQualityGrade(String qualityGrade) { this.qualityGrade = qualityGrade; }
    public String getStorageDetails() { return storageDetails; }
    public void setStorageDetails(String storageDetails) { this.storageDetails = storageDetails; }
    public String getStorageLocation() { return storageLocation; }
    public void setStorageLocation(String storageLocation) { this.storageLocation = storageLocation; }
    public MultipartFile getQualityCertificate() { return qualityCertificate; }
    public void setQualityCertificate(MultipartFile qualityCertificate) { this.qualityCertificate = qualityCertificate; }
    public MultipartFile getHarvestImage() { return harvestImage; }
    public void setHarvestImage(MultipartFile harvestImage) { this.harvestImage = harvestImage; }
}
