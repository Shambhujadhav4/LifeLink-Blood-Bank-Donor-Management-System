package com.lifelink.labinsight.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.lifelink.labinsight.model.FindingSeverity;

import java.util.ArrayList;
import java.util.List;

public class AiAnalysisFindingDto {

    @JsonProperty("test_result_name")
    private String testResultName;

    @JsonProperty("canonical_test_code")
    private String canonicalTestCode;

    @JsonProperty("finding_type")
    private String findingType;

    @JsonProperty("severity")
    private FindingSeverity severity;

    @JsonProperty("interpretation_patient")
    private String interpretationPatient;

    @JsonProperty("interpretation_clinician")
    private String interpretationClinician;

    @JsonProperty("possible_clinical_associations")
    private List<String> possibleClinicalAssociations = new ArrayList<>();

    @JsonProperty("evidence_sources")
    private List<AiEvidenceSourceDto> evidenceSources = new ArrayList<>();

    @JsonProperty("uncertainty_notes")
    private String uncertaintyNotes;

    public AiAnalysisFindingDto() {
    }

    public String getTestResultName() {
        return testResultName;
    }

    public void setTestResultName(String testResultName) {
        this.testResultName = testResultName;
    }

    public String getCanonicalTestCode() {
        return canonicalTestCode;
    }

    public void setCanonicalTestCode(String canonicalTestCode) {
        this.canonicalTestCode = canonicalTestCode;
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

    public List<String> getPossibleClinicalAssociations() {
        return possibleClinicalAssociations;
    }

    public void setPossibleClinicalAssociations(List<String> possibleClinicalAssociations) {
        this.possibleClinicalAssociations = possibleClinicalAssociations;
    }

    public List<AiEvidenceSourceDto> getEvidenceSources() {
        return evidenceSources;
    }

    public void setEvidenceSources(List<AiEvidenceSourceDto> evidenceSources) {
        this.evidenceSources = evidenceSources;
    }

    public String getUncertaintyNotes() {
        return uncertaintyNotes;
    }

    public void setUncertaintyNotes(String uncertaintyNotes) {
        this.uncertaintyNotes = uncertaintyNotes;
    }
}
