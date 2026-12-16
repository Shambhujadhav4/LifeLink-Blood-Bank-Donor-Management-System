package com.lifelink.labinsight.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ConfirmResultsRequest {

    private String laboratoryName;
    private String reportIdentifier;
    private LocalDate collectionDate;
    private LocalDate reportDate;
    private String specimenType;

    @NotEmpty(message = "Confirmed results list cannot be empty")
    @Valid
    private List<ConfirmResultItemDto> results = new ArrayList<>();

    public ConfirmResultsRequest() {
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

    public List<ConfirmResultItemDto> getResults() {
        return results;
    }

    public void setResults(List<ConfirmResultItemDto> results) {
        this.results = results;
    }
}
