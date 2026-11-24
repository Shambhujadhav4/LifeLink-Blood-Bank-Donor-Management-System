package com.lifelink.inventory.model;

import com.lifelink.common.model.BaseEntity;
import com.lifelink.user.model.User;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "unit_release_review")
public class UnitReleaseReview extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "blood_unit_id", nullable = false)
    private BloodUnit bloodUnit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by", nullable = false)
    private User reviewedBy;

    @Column(name = "review_date", nullable = false)
    private Instant reviewDate = Instant.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "decision", nullable = false, length = 20)
    private ReleaseDecision decision;

    @Column(name = "reason")
    private String reason;

    public UnitReleaseReview() {
    }

    public UnitReleaseReview(BloodUnit bloodUnit, User reviewedBy, ReleaseDecision decision, String reason) {
        this.bloodUnit = bloodUnit;
        this.reviewedBy = reviewedBy;
        this.decision = decision;
        this.reason = reason;
        this.reviewDate = Instant.now();
    }

    public BloodUnit getBloodUnit() {
        return bloodUnit;
    }

    public void setBloodUnit(BloodUnit bloodUnit) {
        this.bloodUnit = bloodUnit;
    }

    public User getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(User reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public Instant getReviewDate() {
        return reviewDate;
    }

    public void setReviewDate(Instant reviewDate) {
        this.reviewDate = reviewDate;
    }

    public ReleaseDecision getDecision() {
        return decision;
    }

    public void setDecision(ReleaseDecision decision) {
        this.decision = decision;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
