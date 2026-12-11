package com.agroquantumledger.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "transportation")
public class Transportation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne
    @JoinColumn(name = "distributor_id", nullable = false)
    private User distributor;

    @ManyToOne
    @JoinColumn(name = "retailer_id")
    private User retailer;

    private String vehicleNumber;
    private String driverName;
    private String driverContact;
    private String gpsCoordinates;
    @Column (columnDefinition= "datetime")
    private LocalDate shippingDate;
    private String destination;
    private String warehouse;

    @Column(length = 30)
    private String deliveryStatus = "IN_TRANSIT";

    private String deliveryProofPath;

    @CreationTimestamp
    @Column (columnDefinition= "datetime")
    private LocalDateTime createdAt;

    public Transportation() {
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final Transportation t = new Transportation();
        public Builder product(Product v) { t.product = v; return this; }
        public Builder distributor(User v) { t.distributor = v; return this; }
        public Builder retailer(User v) { t.retailer = v; return this; }
        public Builder vehicleNumber(String v) { t.vehicleNumber = v; return this; }
        public Builder driverName(String v) { t.driverName = v; return this; }
        public Builder driverContact(String v) { t.driverContact = v; return this; }
        public Builder gpsCoordinates(String v) { t.gpsCoordinates = v; return this; }
        public Builder shippingDate(LocalDate v) { t.shippingDate = v; return this; }
        public Builder destination(String v) { t.destination = v; return this; }
        public Builder warehouse(String v) { t.warehouse = v; return this; }
        public Builder deliveryStatus(String v) { t.deliveryStatus = v; return this; }
        public Builder deliveryProofPath(String v) { t.deliveryProofPath = v; return this; }
        public Transportation build() { return t; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public User getDistributor() { return distributor; }
    public void setDistributor(User distributor) { this.distributor = distributor; }
    public User getRetailer() { return retailer; }
    public void setRetailer(User retailer) { this.retailer = retailer; }
    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }
    public String getDriverContact() { return driverContact; }
    public void setDriverContact(String driverContact) { this.driverContact = driverContact; }
    public String getGpsCoordinates() { return gpsCoordinates; }
    public void setGpsCoordinates(String gpsCoordinates) { this.gpsCoordinates = gpsCoordinates; }
    public LocalDate getShippingDate() { return shippingDate; }
    public void setShippingDate(LocalDate shippingDate) { this.shippingDate = shippingDate; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getWarehouse() { return warehouse; }
    public void setWarehouse(String warehouse) { this.warehouse = warehouse; }
    public String getDeliveryStatus() { return deliveryStatus; }
    public void setDeliveryStatus(String deliveryStatus) { this.deliveryStatus = deliveryStatus; }
    public String getDeliveryProofPath() { return deliveryProofPath; }
    public void setDeliveryProofPath(String deliveryProofPath) { this.deliveryProofPath = deliveryProofPath; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
