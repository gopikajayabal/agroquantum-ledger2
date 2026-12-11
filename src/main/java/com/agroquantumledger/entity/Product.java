package com.agroquantumledger.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 64)
    private String productCode;

    @ManyToOne
    @JoinColumn(name = "harvest_id", nullable = false)
    private Harvest harvest;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProductStage currentStage = ProductStage.HARVESTED;

    private String currentHolderEmail;
    private Double price;
    private Boolean available;

    @Column(length = 500)
    private String qrCodeImagePath;

    @CreationTimestamp
    @Column (columnDefinition= "datetime")
    private LocalDateTime createdAt;

    public Product() {
    }

    public enum ProductStage {
        HARVESTED, PROCESSING, PROCESSED, IN_TRANSIT, DISTRIBUTED, RETAIL, SOLD
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final Product p = new Product();
        public Builder productCode(String v) { p.productCode = v; return this; }
        public Builder harvest(Harvest v) { p.harvest = v; return this; }
        public Builder currentStage(ProductStage v) { p.currentStage = v; return this; }
        public Builder currentHolderEmail(String v) { p.currentHolderEmail = v; return this; }
        public Builder price(Double v) { p.price = v; return this; }
        public Builder available(Boolean v) { p.available = v; return this; }
        public Builder qrCodeImagePath(String v) { p.qrCodeImagePath = v; return this; }
        public Product build() { return p; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public Harvest getHarvest() { return harvest; }
    public void setHarvest(Harvest harvest) { this.harvest = harvest; }
    public ProductStage getCurrentStage() { return currentStage; }
    public void setCurrentStage(ProductStage currentStage) { this.currentStage = currentStage; }
    public String getCurrentHolderEmail() { return currentHolderEmail; }
    public void setCurrentHolderEmail(String currentHolderEmail) { this.currentHolderEmail = currentHolderEmail; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public Boolean getAvailable() { return available; }
    public void setAvailable(Boolean available) { this.available = available; }
    public String getQrCodeImagePath() { return qrCodeImagePath; }
    public void setQrCodeImagePath(String qrCodeImagePath) { this.qrCodeImagePath = qrCodeImagePath; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
