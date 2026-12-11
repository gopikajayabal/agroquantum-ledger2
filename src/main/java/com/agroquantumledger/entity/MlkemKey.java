package com.agroquantumledger.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "mlkem_keys")
public class MlkemKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String publicKeyBase64;

    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String privateKeyBase64;

    @Column(length = 30)
    private String algorithm = "ML-KEM-768";

    @CreationTimestamp
    @Column (columnDefinition= "datetime")
    private LocalDateTime createdAt;

    public MlkemKey() {
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final MlkemKey k = new MlkemKey();
        public Builder user(User user) { k.user = user; return this; }
        public Builder publicKeyBase64(String v) { k.publicKeyBase64 = v; return this; }
        public Builder privateKeyBase64(String v) { k.privateKeyBase64 = v; return this; }
        public Builder algorithm(String v) { k.algorithm = v; return this; }
        public MlkemKey build() { return k; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getPublicKeyBase64() { return publicKeyBase64; }
    public void setPublicKeyBase64(String publicKeyBase64) { this.publicKeyBase64 = publicKeyBase64; }
    public String getPrivateKeyBase64() { return privateKeyBase64; }
    public void setPrivateKeyBase64(String privateKeyBase64) { this.privateKeyBase64 = privateKeyBase64; }
    public String getAlgorithm() { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
