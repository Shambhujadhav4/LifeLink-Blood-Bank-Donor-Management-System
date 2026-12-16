package com.lifelink.labinsight.dto;

import com.lifelink.labinsight.model.ReviewStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SubmitReviewRequest {

    @NotNull(message = "Review status is required")
    private ReviewStatus reviewStatus;

    @NotBlank(message = "Clinical assessment must not be empty")
    private String clinicalAssessment;

    private String recommendationsForPatient;
    private String internalNotes;

    public SubmitReviewRequest() {
    }

    public SubmitReviewRequest(ReviewStatus reviewStatus, String clinicalAssessment, String recommendationsForPatient, String internalNotes) {
        this.reviewStatus = reviewStatus;
        this.clinicalAssessment = clinicalAssessment;
        this.recommendationsForPatient = recommendationsForPatient;
        this.internalNotes = internalNotes;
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
}
