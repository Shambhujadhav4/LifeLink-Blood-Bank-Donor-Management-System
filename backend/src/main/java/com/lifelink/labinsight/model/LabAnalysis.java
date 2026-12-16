package com.lifelink.labinsight.model;

import com.lifelink.common.model.BaseEntity;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "lab_analysis")
public class LabAnalysis extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false, unique = true)
    private LabReport report;

    @Column(name = "model_version", nullable = false, length = 50)
    private String modelVersion;

    @Column(name = "ruleset_version", nullable = false, length = 50)
    private String rulesetVersion;

    @Enumerated(EnumType.STRING)
    @Column(name = "overall_risk_level", nullable = false, length = 30)
    private AnalysisRiskLevel overallRiskLevel = AnalysisRiskLevel.NORMAL;

    @Column(name = "abnormal_count", nullable = false)
    private int abnormalCount = 0;

    @Column(name = "critical_count", nullable = false)
    private int criticalCount = 0;

    @Column(name = "executive_summary_patient", columnDefinition = "text")
    private String executiveSummaryPatient;

    @Column(name = "executive_summary_clinician", columnDefinition = "text")
    private String executiveSummaryClinician;

    @OneToMany(mappedBy = "analysis", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AnalysisFinding> findings = new ArrayList<>();

    @OneToMany(mappedBy = "analysis", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ClinicianReview> reviews = new ArrayList<>();

    public LabAnalysis() {
    }

    public LabReport getReport() {
        return report;
    }

    public void setReport(LabReport report) {
        this.report = report;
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

    public List<AnalysisFinding> getFindings() {
        return findings;
    }

    public void setFindings(List<AnalysisFinding> findings) {
        this.findings = findings;
    }

    public List<ClinicianReview> getReviews() {
        return reviews;
    }

    public void setReviews(List<ClinicianReview> reviews) {
        this.reviews = reviews;
    }
}
