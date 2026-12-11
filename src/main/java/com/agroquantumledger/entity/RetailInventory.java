package com.agroquantumledger.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "retail_inventory")
public class RetailInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne
    @JoinColumn(name = "retailer_id", nullable = false)
    private User retailer;

    private Double sellingPrice;
    private Integer stockQuantity;
    private String shelfLocation;

    @CreationTimestamp
    @Column (columnDefinition= "datetime")
    private LocalDateTime createdAt;

    public RetailInventory() {
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final RetailInventory r = new RetailInventory();
        public Builder product(Product v) { r.product = v; return this; }
        public Builder retailer(User v) { r.retailer = v; return this; }
        public Builder sellingPrice(Double v) { r.sellingPrice = v; return this; }
        public Builder stockQuantity(Integer v) { r.stockQuantity = v; return this; }
        public Builder shelfLocation(String v) { r.shelfLocation = v; return this; }
        public RetailInventory build() { return r; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public User getRetailer() { return retailer; }
    public void setRetailer(User retailer) { this.retailer = retailer; }
    public Double getSellingPrice() { return sellingPrice; }
    public void setSellingPrice(Double sellingPrice) { this.sellingPrice = sellingPrice; }
    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
    public String getShelfLocation() { return shelfLocation; }
    public void setShelfLocation(String shelfLocation) { this.shelfLocation = shelfLocation; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
