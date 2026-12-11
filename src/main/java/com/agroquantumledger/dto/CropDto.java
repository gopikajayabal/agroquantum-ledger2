package com.agroquantumledger.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class CropDto {

    @NotNull(message = "Farm is required")
    private Long farmId;

    @NotBlank(message = "Crop name is required")
    private String cropName;

    private String cropVariety;
    private String seedType;
    private String seedSource;
    private LocalDate sowingDate;
    private LocalDate expectedHarvestDate;
    private String fertilizerDetails;
    private String pesticideDetails;
    private String irrigationDetails;
    private String cultivationMethod;

    public Long getFarmId() { return farmId; }
    public void setFarmId(Long farmId) { this.farmId = farmId; }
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
}
