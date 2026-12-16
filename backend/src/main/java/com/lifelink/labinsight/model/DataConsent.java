package com.lifelink.labinsight.model;

import com.lifelink.common.model.BaseEntity;
import com.lifelink.user.model.User;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "data_consent")
public class DataConsent extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @Column(name = "consent_type", nullable = false, length = 50)
    private String consentType;

    @Column(name = "is_granted", nullable = false)
    private boolean granted = false;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", columnDefinition = "text")
    private String userAgent;

    @Column(name = "granted_at", nullable = false)
    private Instant grantedAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    public DataConsent() {
        this.grantedAt = Instant.now();
    }

    public DataConsent(User patient, String consentType, boolean granted, String ipAddress, String userAgent) {
        this.patient = patient;
        this.consentType = consentType;
        this.granted = granted;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.grantedAt = Instant.now();
    }

    public User getPatient() {
        return patient;
    }

    public void setPatient(User patient) {
        this.patient = patient;
    }

    public String getConsentType() {
        return consentType;
    }

    public void setConsentType(String consentType) {
        this.consentType = consentType;
    }

    public boolean isGranted() {
        return granted;
    }

    public void setGranted(boolean granted) {
        this.granted = granted;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public Instant getGrantedAt() {
        return grantedAt;
    }

    public void setGrantedAt(Instant grantedAt) {
        this.grantedAt = grantedAt;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    public void setRevokedAt(Instant revokedAt) {
        this.revokedAt = revokedAt;
    }
}
