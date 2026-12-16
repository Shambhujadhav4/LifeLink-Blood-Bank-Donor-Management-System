package com.lifelink.labinsight.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.lifelink.labinsight.model.AnalysisRiskLevel;

import java.util.ArrayList;
import java.util.List;

public class AiAnalysisResponseDto {

    @JsonProperty("model_version")
    private String modelVersion;

    @JsonProperty("ruleset_version")
    private String rulesetVersion;

    @JsonProperty("overall_risk_level")
    private AnalysisRiskLevel overallRiskLevel;

    @JsonProperty("abnormal_count")
    private int abnormalCount;

    @JsonProperty("critical_count")
    private int criticalCount;

    @JsonProperty("executive_summary_patient")
    private String executiveSummaryPatient;

    @JsonProperty("executive_summary_clinician")
    private String executiveSummaryClinician;

    @JsonProperty("findings")
    private List<AiAnalysisFindingDto> findings = new ArrayList<>();

    public AiAnalysisResponseDto() {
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

    public List<AiAnalysisFindingDto> getFindings() {
        return findings;
    }

    public void setFindings(List<AiAnalysisFindingDto> findings) {
        this.findings = findings;
    }
}
