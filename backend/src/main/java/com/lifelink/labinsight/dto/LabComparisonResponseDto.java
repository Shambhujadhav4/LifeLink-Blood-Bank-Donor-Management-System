package com.lifelink.labinsight.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LabComparisonResponseDto {

    private UUID id;
    private UUID patientId;
    private String patientName;

    private UUID baselineReportId;
    private String baselineLaboratoryName;
    private LocalDate baselineCollectionDate;

    private UUID comparativeReportId;
    private String comparativeLaboratoryName;
    private LocalDate comparativeCollectionDate;

    private int matchingTestsCount;
    private List<TestComparisonItemDto> matchingTestsDelta = new ArrayList<>();
    private List<String> significantDiscrepancies = new ArrayList<>();
    private String clinicalDivergenceSummary;
    private Instant createdAt;

    public LabComparisonResponseDto() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public UUID getBaselineReportId() {
        return baselineReportId;
    }

    public void setBaselineReportId(UUID baselineReportId) {
        this.baselineReportId = baselineReportId;
    }

    public String getBaselineLaboratoryName() {
        return baselineLaboratoryName;
    }

    public void setBaselineLaboratoryName(String baselineLaboratoryName) {
        this.baselineLaboratoryName = baselineLaboratoryName;
    }

    public LocalDate getBaselineCollectionDate() {
        return baselineCollectionDate;
    }

    public void setBaselineCollectionDate(LocalDate baselineCollectionDate) {
        this.baselineCollectionDate = baselineCollectionDate;
    }

    public UUID getComparativeReportId() {
        return comparativeReportId;
    }

    public void setComparativeReportId(UUID comparativeReportId) {
        this.comparativeReportId = comparativeReportId;
    }

    public String getComparativeLaboratoryName() {
        return comparativeLaboratoryName;
    }

    public void setComparativeLaboratoryName(String comparativeLaboratoryName) {
        this.comparativeLaboratoryName = comparativeLaboratoryName;
    }

    public LocalDate getComparativeCollectionDate() {
        return comparativeCollectionDate;
    }

    public void setComparativeCollectionDate(LocalDate comparativeCollectionDate) {
        this.comparativeCollectionDate = comparativeCollectionDate;
    }

    public int getMatchingTestsCount() {
        return matchingTestsCount;
    }

    public void setMatchingTestsCount(int matchingTestsCount) {
        this.matchingTestsCount = matchingTestsCount;
    }

    public List<TestComparisonItemDto> getMatchingTestsDelta() {
        return matchingTestsDelta;
    }

    public void setMatchingTestsDelta(List<TestComparisonItemDto> matchingTestsDelta) {
        this.matchingTestsDelta = matchingTestsDelta;
    }

    public List<String> getSignificantDiscrepancies() {
        return significantDiscrepancies;
    }

    public void setSignificantDiscrepancies(List<String> significantDiscrepancies) {
        this.significantDiscrepancies = significantDiscrepancies;
    }

    public String getClinicalDivergenceSummary() {
        return clinicalDivergenceSummary;
    }

    public void setClinicalDivergenceSummary(String clinicalDivergenceSummary) {
        this.clinicalDivergenceSummary = clinicalDivergenceSummary;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
