package com.agroquantumledger.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "farms")
public class Farm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "farmer_id", nullable = false)
    private User farmer;

    @Column(nullable = false)
    private String farmName;

    private String farmLocation;
    private String state;
    private String district;
    private Double areaInAcres;
    private String soilType;
    private String irrigationSource;
    private String farmRegistrationNumber;

    @CreationTimestamp
    @Column (columnDefinition= "datetime")
    private LocalDateTime createdAt;

    public Farm() {
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final Farm f = new Farm();
        public Builder farmer(User v) { f.farmer = v; return this; }
        public Builder farmName(String v) { f.farmName = v; return this; }
        public Builder farmLocation(String v) { f.farmLocation = v; return this; }
        public Builder state(String v) { f.state = v; return this; }
        public Builder district(String v) { f.district = v; return this; }
        public Builder areaInAcres(Double v) { f.areaInAcres = v; return this; }
        public Builder soilType(String v) { f.soilType = v; return this; }
        public Builder irrigationSource(String v) { f.irrigationSource = v; return this; }
        public Builder farmRegistrationNumber(String v) { f.farmRegistrationNumber = v; return this; }
        public Farm build() { return f; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getFarmer() { return farmer; }
    public void setFarmer(User farmer) { this.farmer = farmer; }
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
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
