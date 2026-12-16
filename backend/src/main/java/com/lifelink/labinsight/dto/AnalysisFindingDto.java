package com.lifelink.labinsight.dto;

import com.lifelink.labinsight.model.FindingSeverity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AnalysisFindingDto {

    private UUID id;
    private UUID testResultId;
    private String testResultName;
    private String canonicalTestCode;
    private String loincCode;
    private String measuredValue;
    private String unit;
    private String findingType;
    private FindingSeverity severity;
    private String interpretationPatient;
    private String interpretationClinician;
    private List<String> possibleClinicalAssociations = new ArrayList<>();
    private List<AiEvidenceSourceDto> evidenceSources = new ArrayList<>();
    private String uncertaintyNotes;

    public AnalysisFindingDto() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getTestResultId() {
        return testResultId;
    }

    public void setTestResultId(UUID testResultId) {
        this.testResultId = testResultId;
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

    public String getLoincCode() {
        return loincCode;
    }

    public void setLoincCode(String loincCode) {
        this.loincCode = loincCode;
    }

    public String getMeasuredValue() {
        return measuredValue;
    }

    public void setMeasuredValue(String measuredValue) {
        this.measuredValue = measuredValue;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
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
