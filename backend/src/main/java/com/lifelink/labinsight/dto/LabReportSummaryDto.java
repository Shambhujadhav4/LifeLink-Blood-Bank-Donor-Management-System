package com.lifelink.labinsight.dto;

import com.lifelink.labinsight.model.LabReportStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class LabReportSummaryDto {
    private UUID id;
    private UUID patientId;
    private String patientName;
    private String laboratoryName;
    private String reportIdentifier;
    private LocalDate collectionDate;
    private LocalDate reportDate;
    private String specimenType;
    private LabReportStatus status;
    private BigDecimal extractionConfidence;
    private int testResultCount;
    private int abnormalResultCount;
    private int criticalResultCount;
    private Instant createdAt;
    private String originalFileName;

    public LabReportSummaryDto() {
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

    public LabReportStatus getStatus() {
        return status;
    }

    public void setStatus(LabReportStatus status) {
        this.status = status;
    }

    public BigDecimal getExtractionConfidence() {
        return extractionConfidence;
    }

    public void setExtractionConfidence(BigDecimal extractionConfidence) {
        this.extractionConfidence = extractionConfidence;
    }

    public int getTestResultCount() {
        return testResultCount;
    }

    public void setTestResultCount(int testResultCount) {
        this.testResultCount = testResultCount;
    }

    public int getAbnormalResultCount() {
        return abnormalResultCount;
    }

    public void setAbnormalResultCount(int abnormalResultCount) {
        this.abnormalResultCount = abnormalResultCount;
    }

    public int getCriticalResultCount() {
        return criticalResultCount;
    }

    public void setCriticalResultCount(int criticalResultCount) {
        this.criticalResultCount = criticalResultCount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }
}
