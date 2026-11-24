package com.lifelink.request.model;

import com.lifelink.common.model.BaseEntity;
import com.lifelink.user.model.User;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "blood_issue")
public class BloodIssue extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = false, unique = true)
    private BloodReservation reservation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "issued_by", nullable = false)
    private User issuedBy;

    @Column(name = "issued_at", nullable = false)
    private Instant issuedAt = Instant.now();

    @Column(name = "recipient_reference", nullable = false)
    private String recipientReference;

    @Column(name = "clinical_notes")
    private String clinicalNotes;

    public BloodIssue() {
    }

    public BloodIssue(BloodReservation reservation, User issuedBy, String recipientReference, String clinicalNotes) {
        this.reservation = reservation;
        this.issuedBy = issuedBy;
        this.recipientReference = recipientReference;
        this.clinicalNotes = clinicalNotes;
        this.issuedAt = Instant.now();
    }

    public BloodReservation getReservation() {
        return reservation;
    }

    public void setReservation(BloodReservation reservation) {
        this.reservation = reservation;
    }

    public User getIssuedBy() {
        return issuedBy;
    }

    public void setIssuedBy(User issuedBy) {
        this.issuedBy = issuedBy;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(Instant issuedAt) {
        this.issuedAt = issuedAt;
    }

    public String getRecipientReference() {
        return recipientReference;
    }

    public void setRecipientReference(String recipientReference) {
        this.recipientReference = recipientReference;
    }

    public String getClinicalNotes() {
        return clinicalNotes;
    }

    public void setClinicalNotes(String clinicalNotes) {
        this.clinicalNotes = clinicalNotes;
    }
}
