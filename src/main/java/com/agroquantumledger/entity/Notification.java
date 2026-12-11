package com.agroquantumledger.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;

    private String title;
    private String message;

    @Column(length = 20)
    private String type = "INFO";

    private boolean isRead = false;

    @CreationTimestamp    
    @Column (columnDefinition= "datetime")
    private LocalDateTime createdAt;

    public Notification() {
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final Notification n = new Notification();
        public Builder recipient(User v) { n.recipient = v; return this; }
        public Builder title(String v) { n.title = v; return this; }
        public Builder message(String v) { n.message = v; return this; }
        public Builder type(String v) { n.type = v; return this; }
        public Builder isRead(boolean v) { n.isRead = v; return this; }
        public Notification build() { return n; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getRecipient() { return recipient; }
    public void setRecipient(User recipient) { this.recipient = recipient; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
