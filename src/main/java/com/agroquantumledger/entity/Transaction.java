package com.agroquantumledger.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "block_id")
    private BlockchainBlock block;

    @ManyToOne
    @JoinColumn(name = "initiator_id", nullable = false)
    private User initiator;

    private String productCode;
    private String transactionType;
    private String description;

    @CreationTimestamp
    @Column (columnDefinition= "datetime")
    private LocalDateTime createdAt;

    public Transaction() {
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final Transaction t = new Transaction();
        public Builder block(BlockchainBlock v) { t.block = v; return this; }
        public Builder initiator(User v) { t.initiator = v; return this; }
        public Builder productCode(String v) { t.productCode = v; return this; }
        public Builder transactionType(String v) { t.transactionType = v; return this; }
        public Builder description(String v) { t.description = v; return this; }
        public Transaction build() { return t; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BlockchainBlock getBlock() { return block; }
    public void setBlock(BlockchainBlock block) { this.block = block; }
    public User getInitiator() { return initiator; }
    public void setInitiator(User initiator) { this.initiator = initiator; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
