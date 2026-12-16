package com.lifelink.labinsight.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AiExtractionResponseDto {

    @JsonProperty("laboratory_name")
    private String laboratoryName;

    @JsonProperty("report_identifier")
    private String reportIdentifier;

    @JsonProperty("patient_name")
    private String patientName;

    @JsonProperty("collection_date")
    private LocalDate collectionDate;

    @JsonProperty("report_date")
    private LocalDate reportDate;

    @JsonProperty("specimen_type")
    private String specimenType;

    @JsonProperty("overall_confidence")
    private BigDecimal overallConfidence = BigDecimal.ONE;

    @JsonProperty("requires_manual_review")
    private boolean requiresManualReview = false;

    @JsonProperty("items")
    private List<AiExtractedItemDto> items = new ArrayList<>();

    public AiExtractionResponseDto() {
    }

    public String getLaboratoryName() {
        return laboratoryName;
    }

    public void setLaboratoryName(String laboratoryName) {
        this.laboratoryName = laboratoryName;
    }

    public String getReportIdentifier() {
        return reportIdentifier;
    }

    public void setReportIdentifier(String reportIdentifier) {
        this.reportIdentifier = reportIdentifier;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public LocalDate getCollectionDate() {
        return collectionDate;
    }

    public void setCollectionDate(LocalDate collectionDate) {
        this.collectionDate = collectionDate;
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public void setReportDate(LocalDate reportDate) {
        this.reportDate = reportDate;
    }

    public String getSpecimenType() {
        return specimenType;
    }

    public void setSpecimenType(String specimenType) {
        this.specimenType = specimenType;
    }

    public BigDecimal getOverallConfidence() {
        return overallConfidence;
    }

    public void setOverallConfidence(BigDecimal overallConfidence) {
        this.overallConfidence = overallConfidence;
    }

    public boolean isRequiresManualReview() {
        return requiresManualReview;
    }

    public void setRequiresManualReview(boolean requiresManualReview) {
        this.requiresManualReview = requiresManualReview;
    }

    public List<AiExtractedItemDto> getItems() {
        return items;
    }

    public void setItems(List<AiExtractedItemDto> items) {
        this.items = items;
    }
}
