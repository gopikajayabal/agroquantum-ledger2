package com.agroquantumledger.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "product_purchase_requests")
public class ProductPurchaseRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne
    @JoinColumn(name = "farmer_id", nullable = false)
    private User farmer;

    @ManyToOne
    @JoinColumn(name = "distributor_id", nullable = false)
    private User distributor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.PENDING;

    @CreationTimestamp
    @Column(updatable = false, columnDefinition = "datetime")
    private LocalDateTime requestedAt;

    @Column(columnDefinition = "datetime")
    private LocalDateTime resolvedAt;

    public enum Status {
        PENDING, APPROVED, DECLINED
    }

    public ProductPurchaseRequest() {
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final ProductPurchaseRequest request = new ProductPurchaseRequest();
        public Builder product(Product value) { request.product = value; return this; }
        public Builder farmer(User value) { request.farmer = value; return this; }
        public Builder distributor(User value) { request.distributor = value; return this; }
        public ProductPurchaseRequest build() { return request; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public User getFarmer() { return farmer; }
    public void setFarmer(User farmer) { this.farmer = farmer; }
    public User getDistributor() { return distributor; }
    public void setDistributor(User distributor) { this.distributor = distributor; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime requestedAt) { this.requestedAt = requestedAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime resolvedAt) { this.resolvedAt = resolvedAt; }
}
