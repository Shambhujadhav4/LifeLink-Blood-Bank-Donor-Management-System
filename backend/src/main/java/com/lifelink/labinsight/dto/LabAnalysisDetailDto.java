package com.lifelink.labinsight.dto;

import com.lifelink.labinsight.model.AnalysisRiskLevel;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LabAnalysisDetailDto {

    private UUID id;
    private UUID reportId;
    private UUID patientId;
    private String patientName;
    private String laboratoryName;
    private LocalDate collectionDate;
    private LocalDate reportDate;
    private String modelVersion;
    private String rulesetVersion;
    private AnalysisRiskLevel overallRiskLevel;
    private int abnormalCount;
    private int criticalCount;
    private String executiveSummaryPatient;
    private String executiveSummaryClinician;
    private Instant createdAt;
    private List<AnalysisFindingDto> findings = new ArrayList<>();
    private List<ClinicianReviewDto> reviews = new ArrayList<>();

    public LabAnalysisDetailDto() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getReportId() {
        return reportId;
    }

    public void setReportId(UUID reportId) {
        this.reportId = reportId;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public void setPatientId(UUID patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getLaboratoryName() {
        return laboratoryName;
    }

    public void setLaboratoryName(String laboratoryName) {
        this.laboratoryName = laboratoryName;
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

    public String getModelVersion() {
        return modelVersion;
    }

    public void setModelVersion(String modelVersion) {
        this.modelVersion = modelVersion;
    }

    public String getRulesetVersion() {
        return rulesetVersion;
    }

    public void setRulesetVersion(String rulesetVersion) {
        this.rulesetVersion = rulesetVersion;
    }

    public AnalysisRiskLevel getOverallRiskLevel() {
        return overallRiskLevel;
    }

    public void setOverallRiskLevel(AnalysisRiskLevel overallRiskLevel) {
        this.overallRiskLevel = overallRiskLevel;
    }

    public int getAbnormalCount() {
        return abnormalCount;
    }

    public void setAbnormalCount(int abnormalCount) {
        this.abnormalCount = abnormalCount;
    }

    public int getCriticalCount() {
        return criticalCount;
    }

    public void setCriticalCount(int criticalCount) {
        this.criticalCount = criticalCount;
    }

    public String getExecutiveSummaryPatient() {
        return executiveSummaryPatient;
    }

    public void setExecutiveSummaryPatient(String executiveSummaryPatient) {
        this.executiveSummaryPatient = executiveSummaryPatient;
    }

    public String getExecutiveSummaryClinician() {
        return executiveSummaryClinician;
    }

    public void setExecutiveSummaryClinician(String executiveSummaryClinician) {
        this.executiveSummaryClinician = executiveSummaryClinician;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public List<AnalysisFindingDto> getFindings() {
        return findings;
    }

    public void setFindings(List<AnalysisFindingDto> findings) {
        this.findings = findings;
    }

    public List<ClinicianReviewDto> getReviews() {
        return reviews;
    }

    public void setReviews(List<ClinicianReviewDto> reviews) {
        this.reviews = reviews;
    }
}
