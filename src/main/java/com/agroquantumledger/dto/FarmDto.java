package com.agroquantumledger.dto;

import jakarta.validation.constraints.NotBlank;

public class FarmDto {

    @NotBlank(message = "Farm name is required")
    private String farmName;

    private String farmLocation;
    private String state;
    private String district;
    private Double areaInAcres;
    private String soilType;
    private String irrigationSource;
    private String farmRegistrationNumber;

    public String getFarmName() { return farmName; }
    public void setFarmName(String farmName) { this.farmName = farmName; }
    public String getFarmLocation() { return farmLocation; }
    public void setFarmLocation(String farmLocation) { this.farmLocation = farmLocation; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public Double getAreaInAcres() { return areaInAcres; }
    public void setAreaInAcres(Double areaInAcres) { this.areaInAcres = areaInAcres; }
    public String getSoilType() { return soilType; }
    public void setSoilType(String soilType) { this.soilType = soilType; }
    public String getIrrigationSource() { return irrigationSource; }
    public void setIrrigationSource(String irrigationSource) { this.irrigationSource = irrigationSource; }
    public String getFarmRegistrationNumber() { return farmRegistrationNumber; }
    public void setFarmRegistrationNumber(String farmRegistrationNumber) { this.farmRegistrationNumber = farmRegistrationNumber; }
}
