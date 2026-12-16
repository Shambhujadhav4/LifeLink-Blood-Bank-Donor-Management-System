package com.lifelink.labinsight.model;

import com.lifelink.common.model.BaseEntity;
import com.lifelink.user.model.User;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "lab_comparison")
public class LabComparison extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "baseline_report_id", nullable = false)
    private LabReport baselineReport;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comparative_report_id", nullable = false)
    private LabReport comparativeReport;

    @Column(name = "matching_tests_count", nullable = false)
    private int matchingTestsCount = 0;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "matching_tests_delta", columnDefinition = "jsonb")
    private String matchingTestsDelta;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "significant_discrepancies", columnDefinition = "jsonb")
    private String significantDiscrepancies;

    @Column(name = "clinical_divergence_summary", columnDefinition = "text")
    private String clinicalDivergenceSummary;

    public LabComparison() {
    }

    public User getPatient() {
        return patient;
    }

    public void setPatient(User patient) {
        this.patient = patient;
    }

    public LabReport getBaselineReport() {
        return baselineReport;
    }

    public void setBaselineReport(LabReport baselineReport) {
        this.baselineReport = baselineReport;
    }

    public LabReport getComparativeReport() {
        return comparativeReport;
    }

    public void setComparativeReport(LabReport comparativeReport) {
        this.comparativeReport = comparativeReport;
    }

    public int getMatchingTestsCount() {
        return matchingTestsCount;
    }

    public void setMatchingTestsCount(int matchingTestsCount) {
        this.matchingTestsCount = matchingTestsCount;
    }

    public String getMatchingTestsDelta() {
        return matchingTestsDelta;
    }

    public void setMatchingTestsDelta(String matchingTestsDelta) {
        this.matchingTestsDelta = matchingTestsDelta;
    }

    public String getSignificantDiscrepancies() {
        return significantDiscrepancies;
    }

    public void setSignificantDiscrepancies(String significantDiscrepancies) {
        this.significantDiscrepancies = significantDiscrepancies;
    }

    public String getClinicalDivergenceSummary() {
        return clinicalDivergenceSummary;
    }

    public void setClinicalDivergenceSummary(String clinicalDivergenceSummary) {
        this.clinicalDivergenceSummary = clinicalDivergenceSummary;
    }
}
