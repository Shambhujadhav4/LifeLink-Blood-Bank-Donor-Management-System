package com.lifelink.labinsight.model;

import com.lifelink.common.model.BaseEntity;
import com.lifelink.user.model.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "lab_report")
public class LabReport extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by", nullable = false)
    private User uploadedBy;

    @Column(name = "laboratory_name")
    private String laboratoryName;

    @Column(name = "report_identifier", length = 100)
    private String reportIdentifier;

    @Column(name = "collection_date")
    private LocalDate collectionDate;

    @Column(name = "report_date")
    private LocalDate reportDate;

    @Column(name = "specimen_type", length = 50)
    private String specimenType;

    @Column(name = "file_storage_path", nullable = false, length = 500)
    private String fileStoragePath;

    @Column(name = "original_file_name", nullable = false)
    private String originalFileName;

    @Column(name = "file_mime_type", nullable = false, length = 100)
    private String fileMimeType;

    @Column(name = "file_size_bytes", nullable = false)
    private Long fileSizeBytes;

    @Column(name = "file_checksum_sha256", nullable = false, length = 64)
    private String fileChecksumSha256;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private LabReportStatus status = LabReportStatus.UPLOADED;

    @Column(name = "extraction_confidence", precision = 4, scale = 3)
    private BigDecimal extractionConfidence = BigDecimal.ZERO;

    @Column(name = "processing_error_message", columnDefinition = "text")
    private String processingErrorMessage;

    @OneToMany(mappedBy = "report", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LabTestResult> testResults = new ArrayList<>();

    @OneToOne(mappedBy = "report", cascade = CascadeType.ALL, orphanRemoval = true)
    private LabAnalysis analysis;

    public LabReport() {
    }

    public LabReport(User patient, User uploadedBy, String fileStoragePath, String originalFileName, String fileMimeType, Long fileSizeBytes, String fileChecksumSha256) {
        this.patient = patient;
        this.uploadedBy = uploadedBy;
        this.fileStoragePath = fileStoragePath;
        this.originalFileName = originalFileName;
        this.fileMimeType = fileMimeType;
        this.fileSizeBytes = fileSizeBytes;
        this.fileChecksumSha256 = fileChecksumSha256;
        this.status = LabReportStatus.UPLOADED;
    }

    public User getPatient() {
        return patient;
    }

    public void setPatient(User patient) {
        this.patient = patient;
    }

    public User getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(User uploadedBy) {
        this.uploadedBy = uploadedBy;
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

    public String getFileStoragePath() {
        return fileStoragePath;
    }

    public void setFileStoragePath(String fileStoragePath) {
        this.fileStoragePath = fileStoragePath;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public String getFileMimeType() {
        return fileMimeType;
    }

    public void setFileMimeType(String fileMimeType) {
        this.fileMimeType = fileMimeType;
    }

    public Long getFileSizeBytes() {
        return fileSizeBytes;
    }

    public void setFileSizeBytes(Long fileSizeBytes) {
        this.fileSizeBytes = fileSizeBytes;
    }

    public String getFileChecksumSha256() {
        return fileChecksumSha256;
    }

    public void setFileChecksumSha256(String fileChecksumSha256) {
        this.fileChecksumSha256 = fileChecksumSha256;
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

    public String getProcessingErrorMessage() {
        return processingErrorMessage;
    }

    public void setProcessingErrorMessage(String processingErrorMessage) {
        this.processingErrorMessage = processingErrorMessage;
    }

    public List<LabTestResult> getTestResults() {
        return testResults;
    }

    public void setTestResults(List<LabTestResult> testResults) {
        this.testResults = testResults;
    }

    public LabAnalysis getAnalysis() {
        return analysis;
    }

    public void setAnalysis(LabAnalysis analysis) {
        this.analysis = analysis;
    }
}
