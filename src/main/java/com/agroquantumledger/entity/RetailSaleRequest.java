package com.agroquantumledger.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@Table(name = "retail_sale_requests")
public class RetailSaleRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne
    @JoinColumn(name = "inventory_id")
    private RetailInventory inventory;

    @ManyToOne
    @JoinColumn(name = "retailer_id", nullable = false)
    private User retailer;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @Column(nullable = false)
    private Double sellingPrice;

    private Integer quantity = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.PENDING;

    @CreationTimestamp
    @Column(updatable = false, columnDefinition = "datetime")
    private LocalDateTime requestedAt;

    @Column(columnDefinition = "datetime")
    private LocalDateTime resolvedAt;

    public enum Status {
        PENDING, CONFIRMED, DECLINED
    }

    public RetailSaleRequest() {
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final RetailSaleRequest request = new RetailSaleRequest();
        public Builder product(Product value) { request.product = value; return this; }
        public Builder inventory(RetailInventory value) { request.inventory = value; return this; }
        public Builder retailer(User value) { request.retailer = value; return this; }
        public Builder customer(User value) { request.customer = value; return this; }
        public Builder sellingPrice(Double value) { request.sellingPrice = value; return this; }
        public Builder quantity(Integer value) { request.quantity = value; return this; }
        public RetailSaleRequest build() { return request; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public RetailInventory getInventory() { return inventory; }
    public void setInventory(RetailInventory inventory) { this.inventory = inventory; }
    public User getRetailer() { return retailer; }
    public void setRetailer(User retailer) { this.retailer = retailer; }
    public User getCustomer() { return customer; }
    public void setCustomer(User customer) { this.customer = customer; }
    public Double getSellingPrice() { return sellingPrice; }
    public void setSellingPrice(Double sellingPrice) { this.sellingPrice = sellingPrice; }
    public Integer getQuantity() { return quantity == null ? 1 : quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public BigDecimal getUnitPrice() {
        return sellingPrice == null
                ? BigDecimal.ZERO.setScale(2)
                : BigDecimal.valueOf(sellingPrice).setScale(2, RoundingMode.HALF_UP);
    }
    public BigDecimal getTotalPrice() {
        return getUnitPrice().multiply(BigDecimal.valueOf(getQuantity()));
    }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime requestedAt) { this.requestedAt = requestedAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }
}
