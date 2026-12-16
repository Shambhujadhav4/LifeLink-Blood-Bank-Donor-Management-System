package com.lifelink.labinsight.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class CompareReportsRequest {

    private UUID patientId;

    @NotNull(message = "Baseline report ID is required")
    private UUID baselineReportId;

    @NotNull(message = "Comparative report ID is required")
    private UUID comparativeReportId;

    public CompareReportsRequest() {
    }

    public CompareReportsRequest(UUID patientId, UUID baselineReportId, UUID comparativeReportId) {
        this.patientId = patientId;
        this.baselineReportId = baselineReportId;
        this.comparativeReportId = comparativeReportId;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public void setPatientId(UUID patientId) {
        this.patientId = patientId;
    }

    public UUID getBaselineReportId() {
        return baselineReportId;
    }

    public void setBaselineReportId(UUID baselineReportId) {
        this.baselineReportId = baselineReportId;
    }

    public UUID getComparativeReportId() {
        return comparativeReportId;
    }

    public void setComparativeReportId(UUID comparativeReportId) {
        this.comparativeReportId = comparativeReportId;
    }
}
