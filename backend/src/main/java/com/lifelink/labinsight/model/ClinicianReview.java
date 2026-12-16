package com.lifelink.labinsight.model;

import com.lifelink.common.model.BaseEntity;
import com.lifelink.user.model.User;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "clinician_review")
public class ClinicianReview extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analysis_id", nullable = false)
    private LabAnalysis analysis;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id", nullable = false)
    private User reviewer;

    @Enumerated(EnumType.STRING)
    @Column(name = "review_status", nullable = false, length = 30)
    private ReviewStatus reviewStatus = ReviewStatus.PENDING;

    @Column(name = "clinical_assessment", columnDefinition = "text")
    private String clinicalAssessment;

    @Column(name = "recommendations_for_patient", columnDefinition = "text")
    private String recommendationsForPatient;

    @Column(name = "internal_notes", columnDefinition = "text")
    private String internalNotes;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    public ClinicianReview() {
    }

    public LabAnalysis getAnalysis() {
        return analysis;
    }

    public void setAnalysis(LabAnalysis analysis) {
        this.analysis = analysis;
    }

    public User getReviewer() {
        return reviewer;
    }

    public void setReviewer(User reviewer) {
        this.reviewer = reviewer;
    }

    public ReviewStatus getReviewStatus() {
        return reviewStatus;
    }

    public void setReviewStatus(ReviewStatus reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public String getClinicalAssessment() {
        return clinicalAssessment;
    }

    public void setClinicalAssessment(String clinicalAssessment) {
        this.clinicalAssessment = clinicalAssessment;
    }

    public String getRecommendationsForPatient() {
        return recommendationsForPatient;
    }

    public void setRecommendationsForPatient(String recommendationsForPatient) {
        this.recommendationsForPatient = recommendationsForPatient;
    }

    public String getInternalNotes() {
        return internalNotes;
    }

    public void setInternalNotes(String internalNotes) {
        this.internalNotes = internalNotes;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(Instant reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
}
