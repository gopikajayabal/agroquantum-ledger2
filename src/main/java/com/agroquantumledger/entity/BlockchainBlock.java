package com.agroquantumledger.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "blockchain_blocks")
public class BlockchainBlock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long blockId;

   
    @Column (columnDefinition= "datetime")
    private LocalDateTime timestamp;

    @Column(nullable = false, length = 128)
    private String previousHash;

    @Column(nullable = false, length = 128)
    private String currentHash;

    private String productCode;
    private String batchNumber;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role userRole;

    @Column(nullable = false, length = 40)
    private String transactionType;

    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String transactionData;

    /** Kyber/ML-KEM encapsulation of the AES shared secret. Empty on pre-PQC blocks. */
    @Column(columnDefinition = "LONGTEXT")
    private String kemEncapsulation;

    /** AES-GCM IV (Base64) used with the decapsulated shared secret. */
    @Column(length = 64)
    private String kemIv;

    @Column(nullable = false, columnDefinition = "bit(1) default 0")
    private boolean payloadEncrypted = false;

    /** Plaintext JSON filled in-memory after ML-KEM decapsulation; not persisted. */
    @Transient
    private String decryptedTransactionData;

    @Column(nullable = false, length = 128)
    private String sha256Hash;

    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String digitalSignature;

    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String publicKey;

    @Column(nullable = false)
    private long nonce;

    @Column(nullable = false, length = 20)
    private String status = "VALID";

    public BlockchainBlock() {
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final BlockchainBlock b = new BlockchainBlock();
        public Builder timestamp(LocalDateTime v) { b.timestamp = v; return this; }
        public Builder previousHash(String v) { b.previousHash = v; return this; }
        public Builder currentHash(String v) { b.currentHash = v; return this; }
        public Builder productCode(String v) { b.productCode = v; return this; }
        public Builder batchNumber(String v) { b.batchNumber = v; return this; }
        public Builder user(User v) { b.user = v; return this; }
        public Builder userRole(Role v) { b.userRole = v; return this; }
        public Builder transactionType(String v) { b.transactionType = v; return this; }
        public Builder transactionData(String v) { b.transactionData = v; return this; }
        public Builder kemEncapsulation(String v) { b.kemEncapsulation = v; return this; }
        public Builder kemIv(String v) { b.kemIv = v; return this; }
        public Builder payloadEncrypted(boolean v) { b.payloadEncrypted = v; return this; }
        public Builder sha256Hash(String v) { b.sha256Hash = v; return this; }
        public Builder digitalSignature(String v) { b.digitalSignature = v; return this; }
        public Builder publicKey(String v) { b.publicKey = v; return this; }
        public Builder nonce(long v) { b.nonce = v; return this; }
        public Builder status(String v) { b.status = v; return this; }
        public BlockchainBlock build() { return b; }
    }

    public Long getBlockId() { return blockId; }
    public void setBlockId(Long blockId) { this.blockId = blockId; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public String getPreviousHash() { return previousHash; }
    public void setPreviousHash(String previousHash) { this.previousHash = previousHash; }
    public String getCurrentHash() { return currentHash; }
    public void setCurrentHash(String currentHash) { this.currentHash = currentHash; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Role getUserRole() { return userRole; }
    public void setUserRole(Role userRole) { this.userRole = userRole; }
    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }
    public String getTransactionData() { return transactionData; }
    public void setTransactionData(String transactionData) { this.transactionData = transactionData; }
    public String getKemEncapsulation() { return kemEncapsulation; }
    public void setKemEncapsulation(String kemEncapsulation) { this.kemEncapsulation = kemEncapsulation; }
    public String getKemIv() { return kemIv; }
    public void setKemIv(String kemIv) { this.kemIv = kemIv; }
    public boolean isPayloadEncrypted() { return payloadEncrypted; }
    public void setPayloadEncrypted(boolean payloadEncrypted) { this.payloadEncrypted = payloadEncrypted; }
    public String getDecryptedTransactionData() { return decryptedTransactionData; }
    public void setDecryptedTransactionData(String decryptedTransactionData) { this.decryptedTransactionData = decryptedTransactionData; }

    /** Plaintext for views: decrypted JSON when available, otherwise the stored field. */
    public String getDisplayPayload() {
        if (decryptedTransactionData != null && !decryptedTransactionData.isBlank()) {
            return decryptedTransactionData;
        }
        return transactionData;
    }

    public String getSha256Hash() { return sha256Hash; }
    public void setSha256Hash(String sha256Hash) { this.sha256Hash = sha256Hash; }
    public String getDigitalSignature() { return digitalSignature; }
    public void setDigitalSignature(String digitalSignature) { this.digitalSignature = digitalSignature; }
    public String getPublicKey() { return publicKey; }
    public void setPublicKey(String publicKey) { this.publicKey = publicKey; }
    public long getNonce() { return nonce; }
    public void setNonce(long nonce) { this.nonce = nonce; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
