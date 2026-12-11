package com.agroquantumledger.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String actorEmail;
    private String action;
    private String entityType;
    private String entityId;
    private String ipAddress;

    @Column(length = 1000)
    private String details;

    @CreationTimestamp
    @Column (columnDefinition= "datetime")
    private LocalDateTime createdAt;

    public AuditLog() {
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final AuditLog a = new AuditLog();
        public Builder actorEmail(String v) { a.actorEmail = v; return this; }
        public Builder action(String v) { a.action = v; return this; }
        public Builder entityType(String v) { a.entityType = v; return this; }
        public Builder entityId(String v) { a.entityId = v; return this; }
        public Builder ipAddress(String v) { a.ipAddress = v; return this; }
        public Builder details(String v) { a.details = v; return this; }
        public AuditLog build() { return a; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getActorEmail() { return actorEmail; }
    public void setActorEmail(String actorEmail) { this.actorEmail = actorEmail; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }
    public String getEntityId() { return entityId; }
    public void setEntityId(String entityId) { this.entityId = entityId; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
