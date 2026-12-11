package com.agroquantumledger.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "processing")
public class ProcessingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne
    @JoinColumn(name = "processor_id", nullable = false)
    private User processor;

    private Boolean cleaningDone;
    private Boolean sortingDone;
    private String packagingType;
    private String qualityTestResult;
    @Column (columnDefinition= "datetime")
    private LocalDate expiryDate;
    private String storageInformation;

    @CreationTimestamp
    @Column (columnDefinition= "datetime")
    private LocalDateTime createdAt;

    public ProcessingRecord() {
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final ProcessingRecord r = new ProcessingRecord();
        public Builder product(Product v) { r.product = v; return this; }
        public Builder processor(User v) { r.processor = v; return this; }
        public Builder cleaningDone(Boolean v) { r.cleaningDone = v; return this; }
        public Builder sortingDone(Boolean v) { r.sortingDone = v; return this; }
        public Builder packagingType(String v) { r.packagingType = v; return this; }
        public Builder qualityTestResult(String v) { r.qualityTestResult = v; return this; }
        public Builder expiryDate(LocalDate v) { r.expiryDate = v; return this; }
        public Builder storageInformation(String v) { r.storageInformation = v; return this; }
        public ProcessingRecord build() { return r; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public User getProcessor() { return processor; }
    public void setProcessor(User processor) { this.processor = processor; }
    public Boolean getCleaningDone() { return cleaningDone; }
    public void setCleaningDone(Boolean cleaningDone) { this.cleaningDone = cleaningDone; }
    public Boolean getSortingDone() { return sortingDone; }
    public void setSortingDone(Boolean sortingDone) { this.sortingDone = sortingDone; }
    public String getPackagingType() { return packagingType; }
    public void setPackagingType(String packagingType) { this.packagingType = packagingType; }
    public String getQualityTestResult() { return qualityTestResult; }
    public void setQualityTestResult(String qualityTestResult) { this.qualityTestResult = qualityTestResult; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public String getStorageInformation() { return storageInformation; }
    public void setStorageInformation(String storageInformation) { this.storageInformation = storageInformation; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
