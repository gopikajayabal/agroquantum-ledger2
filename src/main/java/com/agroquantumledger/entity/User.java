package com.agroquantumledger.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false, unique = true, length = 36)
    private String uuid;

    @Column(nullable = false, length = 150)
    private String fullName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 20)
    private String mobileNumber;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    private String organization;
    private String address;
    private String state;
    private String district;
    private String country;
    private String postalCode;
    private String governmentId;
    private String profilePhotoPath;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(nullable = false)
    private boolean approved = true;

    @Column(nullable = false)
    private boolean emailVerified = false;

    @CreationTimestamp
    @Column(updatable = false,columnDefinition = "datetime")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column (columnDefinition= "datetime")
    private LocalDateTime updatedAt;

    public User() {
    }

    @PrePersist
    public void prePersist() {
        if (this.uuid == null) {
            this.uuid = UUID.randomUUID().toString();
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final User u = new User();

        public Builder id(Long id) { u.id = id; return this; }
        public Builder uuid(String uuid) { u.uuid = uuid; return this; }
        public Builder fullName(String fullName) { u.fullName = fullName; return this; }
        public Builder email(String email) { u.email = email; return this; }
        public Builder mobileNumber(String mobileNumber) { u.mobileNumber = mobileNumber; return this; }
        public Builder password(String password) { u.password = password; return this; }
        public Builder role(Role role) { u.role = role; return this; }
        public Builder organization(String organization) { u.organization = organization; return this; }
        public Builder address(String address) { u.address = address; return this; }
        public Builder state(String state) { u.state = state; return this; }
        public Builder district(String district) { u.district = district; return this; }
        public Builder country(String country) { u.country = country; return this; }
        public Builder postalCode(String postalCode) { u.postalCode = postalCode; return this; }
        public Builder governmentId(String governmentId) { u.governmentId = governmentId; return this; }
        public Builder profilePhotoPath(String profilePhotoPath) { u.profilePhotoPath = profilePhotoPath; return this; }
        public Builder enabled(boolean enabled) { u.enabled = enabled; return this; }
        public Builder approved(boolean approved) { u.approved = approved; return this; }
        public Builder emailVerified(boolean emailVerified) { u.emailVerified = emailVerified; return this; }
        public User build() { return u; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUuid() { return uuid; }
    public void setUuid(String uuid) { this.uuid = uuid; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public String getOrganization() { return organization; }
    public void setOrganization(String organization) { this.organization = organization; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
    public String getGovernmentId() { return governmentId; }
    public void setGovernmentId(String governmentId) { this.governmentId = governmentId; }
    public String getProfilePhotoPath() { return profilePhotoPath; }
    public void setProfilePhotoPath(String profilePhotoPath) { this.profilePhotoPath = profilePhotoPath; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }
    public boolean isEmailVerified() { return emailVerified; }
    public void setEmailVerified(boolean emailVerified) { this.emailVerified = emailVerified; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
