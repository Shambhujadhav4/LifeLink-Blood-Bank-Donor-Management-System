package com.lifelink.labinsight.model;

import com.lifelink.common.model.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "analysis_finding")
public class AnalysisFinding extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analysis_id", nullable = false)
    private LabAnalysis analysis;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_result_id", nullable = false)
    private LabTestResult testResult;

    @Column(name = "finding_type", nullable = false, length = 50)
    private String findingType;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 30)
    private FindingSeverity severity = FindingSeverity.MODERATE;

    @Column(name = "interpretation_patient", nullable = false, columnDefinition = "text")
    private String interpretationPatient;

    @Column(name = "interpretation_clinician", nullable = false, columnDefinition = "text")
    private String interpretationClinician;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "possible_clinical_associations", columnDefinition = "jsonb")
    private String possibleClinicalAssociations;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "evidence_sources", columnDefinition = "jsonb")
    private String evidenceSources;

    @Column(name = "uncertainty_notes", columnDefinition = "text")
    private String uncertaintyNotes;

    public AnalysisFinding() {
    }

    public LabAnalysis getAnalysis() {
        return analysis;
    }

    public void setAnalysis(LabAnalysis analysis) {
        this.analysis = analysis;
    }

    public LabTestResult getTestResult() {
        return testResult;
    }

    public void setTestResult(LabTestResult testResult) {
        this.testResult = testResult;
    }

    public String getFindingType() {
        return findingType;
    }

    public void setFindingType(String findingType) {
        this.findingType = findingType;
    }

    public FindingSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(FindingSeverity severity) {
        this.severity = severity;
    }

    public String getInterpretationPatient() {
        return interpretationPatient;
    }

    public void setInterpretationPatient(String interpretationPatient) {
        this.interpretationPatient = interpretationPatient;
    }

    public String getInterpretationClinician() {
        return interpretationClinician;
    }

    public void setInterpretationClinician(String interpretationClinician) {
        this.interpretationClinician = interpretationClinician;
    }

    public String getPossibleClinicalAssociations() {
        return possibleClinicalAssociations;
    }

    public void setPossibleClinicalAssociations(String possibleClinicalAssociations) {
        this.possibleClinicalAssociations = possibleClinicalAssociations;
    }

    public String getEvidenceSources() {
        return evidenceSources;
    }

    public void setEvidenceSources(String evidenceSources) {
        this.evidenceSources = evidenceSources;
    }

    public String getUncertaintyNotes() {
        return uncertaintyNotes;
    }

    public void setUncertaintyNotes(String uncertaintyNotes) {
        this.uncertaintyNotes = uncertaintyNotes;
    }
}
