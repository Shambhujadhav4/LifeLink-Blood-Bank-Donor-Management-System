package com.lifelink.labinsight.service.impl;

import com.lifelink.common.exception.ConflictException;
import com.lifelink.common.exception.ForbiddenException;
import com.lifelink.common.exception.ResourceNotFoundException;
import com.lifelink.labinsight.client.AiServiceClient;
import com.lifelink.labinsight.dto.*;
import com.lifelink.labinsight.model.*;
import com.lifelink.labinsight.repository.LabReportRepository;
import com.lifelink.labinsight.repository.LabTestResultRepository;
import com.lifelink.labinsight.repository.PatientProfileRepository;
import com.lifelink.labinsight.service.FileStorageService;
import com.lifelink.labinsight.service.LabReportService;
import com.lifelink.user.model.Role;
import com.lifelink.user.model.User;
import com.lifelink.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class LabReportServiceImpl implements LabReportService {

    private static final Logger log = LoggerFactory.getLogger(LabReportServiceImpl.class);

    private final LabReportRepository labReportRepository;
    private final LabTestResultRepository labTestResultRepository;
    private final UserRepository userRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final FileStorageService fileStorageService;
    private final AiServiceClient aiServiceClient;

    public LabReportServiceImpl(
            LabReportRepository labReportRepository,
            LabTestResultRepository labTestResultRepository,
            UserRepository userRepository,
            PatientProfileRepository patientProfileRepository,
            FileStorageService fileStorageService,
            AiServiceClient aiServiceClient) {
        this.labReportRepository = labReportRepository;
        this.labTestResultRepository = labTestResultRepository;
        this.userRepository = userRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.fileStorageService = fileStorageService;
        this.aiServiceClient = aiServiceClient;
    }

    @Override
    public LabReportDetailDto uploadReport(MultipartFile file, UUID patientId, User currentUser) {
        User targetPatient = resolveTargetPatient(patientId, currentUser);

        // Store file physically & calculate checksum
        StoredFileInfo storedFileInfo = fileStorageService.storeFile(file);

        // Duplicate Check (TC-11)
        Optional<LabReport> existingDuplicate = labReportRepository.findByFileChecksumSha256(storedFileInfo.getChecksumSha256());
        if (existingDuplicate.isPresent() && existingDuplicate.get().getPatient().getId().equals(targetPatient.getId())) {
            fileStorageService.deleteFile(storedFileInfo.getStoragePath());
            throw new ConflictException("A report with identical content has already been uploaded for this patient (Report ID: "
                    + existingDuplicate.get().getId() + "). Duplicate uploads are prevented.");
        }

        // Initialize LabReport
        LabReport report = new LabReport(
                targetPatient,
                currentUser,
                storedFileInfo.getStoragePath(),
                storedFileInfo.getOriginalFileName(),
                storedFileInfo.getMimeType(),
                storedFileInfo.getSizeBytes(),
                storedFileInfo.getChecksumSha256()
        );
        report = labReportRepository.save(report);

        // Call AI Extraction Service (PyMuPDF / OCR)
        try {
            report.setStatus(LabReportStatus.PROCESSING);
            AiExtractionResponseDto extractionResponse = aiServiceClient.extractReport(file, targetPatient.getId().toString());

            if (extractionResponse.getLaboratoryName() != null && !extractionResponse.getLaboratoryName().isBlank()) {
                report.setLaboratoryName(extractionResponse.getLaboratoryName());
            }
            if (extractionResponse.getReportIdentifier() != null) {
                report.setReportIdentifier(extractionResponse.getReportIdentifier());
            }
            if (extractionResponse.getCollectionDate() != null) {
                report.setCollectionDate(extractionResponse.getCollectionDate());
            }
            if (extractionResponse.getReportDate() != null) {
                report.setReportDate(extractionResponse.getReportDate());
            }
            if (extractionResponse.getSpecimenType() != null) {
                report.setSpecimenType(extractionResponse.getSpecimenType());
            }
            if (extractionResponse.getOverallConfidence() != null) {
                report.setExtractionConfidence(extractionResponse.getOverallConfidence());
            }

            // Save test results
            List<LabTestResult> testResults = new ArrayList<>();
            for (AiExtractedItemDto item : extractionResponse.getItems()) {
                LabTestResult tr = new LabTestResult();
                tr.setReport(report);
                tr.setRawTestName(item.getRawTestName());
                tr.setCanonicalTestCode(item.getCanonicalTestCode());
                tr.setLoincCode(item.getLoincCode());
                tr.setRawValue(item.getRawValue());
                tr.setNumericValue(item.getNumericValue());
                tr.setRawUnit(item.getRawUnit());
                tr.setNormalizedValue(item.getNormalizedValue());
                tr.setNormalizedUnit(item.getNormalizedUnit());
                tr.setRefRangeLow(item.getRefRangeLow());
                tr.setRefRangeHigh(item.getRefRangeHigh());
                tr.setRefRangeText(item.getRefRangeText());
                tr.setOriginalLabFlag(item.getOriginalLabFlag());
                tr.setComputedFlag(item.getComputedFlag() != null ? item.getComputedFlag() : ComputedFlag.UNKNOWN_REFERENCE_RANGE);
                tr.setTestingMethod(item.getTestingMethod());
                tr.setConfidenceScore(item.getConfidenceScore() != null ? item.getConfidenceScore() : BigDecimal.ONE);
                tr.setManuallyCorrected(false);
                testResults.add(tr);
            }
            labTestResultRepository.saveAll(testResults);
            report.getTestResults().clear();
            report.getTestResults().addAll(testResults);

            report.setStatus(LabReportStatus.EXTRACTED);
        } catch (Exception e) {
            log.warn("AI extraction encountered an issue for report {}: {}", report.getId(), e.getMessage());
            report.setStatus(LabReportStatus.FAILED);
            report.setProcessingErrorMessage(e.getMessage());
        }

        report = labReportRepository.save(report);
        return mapToDetailDto(report);
    }

    @Override
    @Transactional(readOnly = true)
    public LabReportDetailDto getReportById(UUID reportId, User currentUser) {
        LabReport report = findAndAuthorizeReport(reportId, currentUser);
        return mapToDetailDto(report);
    }

    @Override
    @Transactional(readOnly = true)
    public Resource getReportFileResource(UUID reportId, User currentUser) {
        LabReport report = findAndAuthorizeReport(reportId, currentUser);
        return fileStorageService.loadFileAsResource(report.getFileStoragePath());
    }

    @Override
    @Transactional(readOnly = true)
    public String getReportFileMimeType(UUID reportId, User currentUser) {
        LabReport report = findAndAuthorizeReport(reportId, currentUser);
        return report.getFileMimeType();
    }

    @Override
    @Transactional(readOnly = true)
    public String getReportOriginalFileName(UUID reportId, User currentUser) {
        LabReport report = findAndAuthorizeReport(reportId, currentUser);
        return report.getOriginalFileName();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LabReportSummaryDto> listReports(UUID patientId, LabReportStatus status, Pageable pageable, User currentUser) {
        UUID effectivePatientId;
        if (currentUser.getRole() == Role.PATIENT || currentUser.getRole() == Role.DONOR) {
            effectivePatientId = currentUser.getId();
        } else {
            effectivePatientId = patientId;
        }

        Page<LabReport> reports;
        if (effectivePatientId != null && status != null) {
            reports = labReportRepository.findByPatientIdAndStatus(effectivePatientId, status, pageable);
        } else if (effectivePatientId != null) {
            reports = labReportRepository.findByPatientId(effectivePatientId, pageable);
        } else if (status != null) {
            reports = labReportRepository.findByStatus(status, pageable);
        } else {
            reports = labReportRepository.findAll(pageable);
        }

        return reports.map(this::mapToSummaryDto);
    }

    @Override
    public LabReportDetailDto confirmResults(UUID reportId, ConfirmResultsRequest request, User currentUser) {
        LabReport report = findAndAuthorizeReport(reportId, currentUser);

        if (request.getLaboratoryName() != null && !request.getLaboratoryName().isBlank()) {
            report.setLaboratoryName(request.getLaboratoryName());
        }
        if (request.getReportIdentifier() != null) {
            report.setReportIdentifier(request.getReportIdentifier());
        }
        if (request.getCollectionDate() != null) {
            report.setCollectionDate(request.getCollectionDate());
        }
        if (request.getReportDate() != null) {
            report.setReportDate(request.getReportDate());
        }
        if (request.getSpecimenType() != null) {
            report.setSpecimenType(request.getSpecimenType());
        }

        // Remove old results and replace with verified results
        labTestResultRepository.deleteAll(report.getTestResults());
        report.getTestResults().clear();

        List<LabTestResult> verifiedResults = new ArrayList<>();
        for (ConfirmResultItemDto item : request.getResults()) {
            LabTestResult result = new LabTestResult();
            result.setReport(report);
            result.setRawTestName(item.getRawTestName());
            result.setCanonicalTestCode(item.getCanonicalTestCode());
            result.setLoincCode(item.getLoincCode());
            result.setRawValue(item.getRawValue());
            result.setNumericValue(item.getNumericValue());
            result.setRawUnit(item.getRawUnit());
            result.setNormalizedValue(item.getNormalizedValue() != null ? item.getNormalizedValue() : item.getNumericValue());
            result.setNormalizedUnit(item.getNormalizedUnit() != null ? item.getNormalizedUnit() : item.getRawUnit());
            result.setRefRangeLow(item.getRefRangeLow());
            result.setRefRangeHigh(item.getRefRangeHigh());
            result.setRefRangeText(item.getRefRangeText());
            result.setOriginalLabFlag(item.getOriginalLabFlag());
            result.setComputedFlag(item.getComputedFlag() != null ? item.getComputedFlag() : ComputedFlag.UNKNOWN_REFERENCE_RANGE);
            result.setTestingMethod(item.getTestingMethod());
            result.setConfidenceScore(BigDecimal.ONE);
            result.setManuallyCorrected(true); // Confirmed by human-in-the-loop
            verifiedResults.add(result);
        }

        labTestResultRepository.saveAll(verifiedResults);
        report.getTestResults().addAll(verifiedResults);
        report.setStatus(LabReportStatus.VERIFIED);
        report.setExtractionConfidence(BigDecimal.ONE); // Human verified

        report = labReportRepository.save(report);
        return mapToDetailDto(report);
    }

    @Override
    public LabReportDetailDto reprocessReport(UUID reportId, User currentUser) {
        LabReport report = findAndAuthorizeReport(reportId, currentUser);
        Resource fileResource = fileStorageService.loadFileAsResource(report.getFileStoragePath());
        
        // Retry extraction
        try {
            report.setStatus(LabReportStatus.PROCESSING);
            report.setProcessingErrorMessage(null);
            report = labReportRepository.save(report);

            // Re-call AI service using file on disk
            // Clear prior test results if any
            labTestResultRepository.deleteAll(report.getTestResults());
            report.getTestResults().clear();

            AiExtractionResponseDto extractionResponse = aiServiceClient.extractReport(
                    new InMemoryMultipartFile(fileResource, report.getOriginalFileName(), report.getFileMimeType()),
                    report.getPatient().getId().toString()
            );

            if (extractionResponse.getLaboratoryName() != null) {
                report.setLaboratoryName(extractionResponse.getLaboratoryName());
            }
            if (extractionResponse.getReportIdentifier() != null) {
                report.setReportIdentifier(extractionResponse.getReportIdentifier());
            }
            if (extractionResponse.getCollectionDate() != null) {
                report.setCollectionDate(extractionResponse.getCollectionDate());
            }
            if (extractionResponse.getReportDate() != null) {
                report.setReportDate(extractionResponse.getReportDate());
            }
            if (extractionResponse.getSpecimenType() != null) {
                report.setSpecimenType(extractionResponse.getSpecimenType());
            }
            if (extractionResponse.getOverallConfidence() != null) {
                report.setExtractionConfidence(extractionResponse.getOverallConfidence());
            }

            List<LabTestResult> testResults = new ArrayList<>();
            for (AiExtractedItemDto item : extractionResponse.getItems()) {
                LabTestResult tr = new LabTestResult();
                tr.setReport(report);
                tr.setRawTestName(item.getRawTestName());
                tr.setCanonicalTestCode(item.getCanonicalTestCode());
                tr.setLoincCode(item.getLoincCode());
                tr.setRawValue(item.getRawValue());
                tr.setNumericValue(item.getNumericValue());
                tr.setRawUnit(item.getRawUnit());
                tr.setNormalizedValue(item.getNormalizedValue());
                tr.setNormalizedUnit(item.getNormalizedUnit());
                tr.setRefRangeLow(item.getRefRangeLow());
                tr.setRefRangeHigh(item.getRefRangeHigh());
                tr.setRefRangeText(item.getRefRangeText());
                tr.setOriginalLabFlag(item.getOriginalLabFlag());
                tr.setComputedFlag(item.getComputedFlag() != null ? item.getComputedFlag() : ComputedFlag.UNKNOWN_REFERENCE_RANGE);
                tr.setTestingMethod(item.getTestingMethod());
                tr.setConfidenceScore(item.getConfidenceScore() != null ? item.getConfidenceScore() : BigDecimal.ONE);
                tr.setManuallyCorrected(false);
                testResults.add(tr);
            }
            labTestResultRepository.saveAll(testResults);
            report.getTestResults().addAll(testResults);
            report.setStatus(LabReportStatus.EXTRACTED);
        } catch (Exception e) {
            log.warn("Reprocessing failed for report {}: {}", report.getId(), e.getMessage());
            report.setStatus(LabReportStatus.FAILED);
            report.setProcessingErrorMessage(e.getMessage());
        }

        report = labReportRepository.save(report);
        return mapToDetailDto(report);
    }

    private User resolveTargetPatient(UUID patientId, User currentUser) {
        if (patientId == null || patientId.equals(currentUser.getId())) {
            return currentUser;
        }

        // Non-patient upload check (TC-12)
        if (currentUser.getRole() == Role.PATIENT || currentUser.getRole() == Role.DONOR) {
            throw new ForbiddenException("Patients and Donors cannot upload reports on behalf of other individuals.");
        }

        return userRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient with ID " + patientId + " not found."));
    }

    private LabReport findAndAuthorizeReport(UUID reportId, User currentUser) {
        LabReport report = labReportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratory report with ID " + reportId + " not found."));

        // Role authorization check (TC-13)
        if (currentUser.getRole() == Role.PATIENT || currentUser.getRole() == Role.DONOR) {
            if (!report.getPatient().getId().equals(currentUser.getId())) {
                throw new ForbiddenException("Access Denied: You do not have permission to view or modify this laboratory report.");
            }
        }
        return report;
    }

    private LabReportSummaryDto mapToSummaryDto(LabReport report) {
        LabReportSummaryDto dto = new LabReportSummaryDto();
        dto.setId(report.getId());
        dto.setPatientId(report.getPatient().getId());
        dto.setPatientName(getPatientDisplayName(report.getPatient()));
        dto.setLaboratoryName(report.getLaboratoryName());
        dto.setReportIdentifier(report.getReportIdentifier());
        dto.setCollectionDate(report.getCollectionDate());
        dto.setReportDate(report.getReportDate());
        dto.setSpecimenType(report.getSpecimenType());
        dto.setStatus(report.getStatus());
        dto.setExtractionConfidence(report.getExtractionConfidence());
        dto.setCreatedAt(report.getCreatedAt());
        dto.setOriginalFileName(report.getOriginalFileName());

        List<LabTestResult> results = report.getTestResults();
        dto.setTestResultCount(results != null ? results.size() : 0);

        int abnormal = 0;
        int critical = 0;
        if (results != null) {
            for (LabTestResult r : results) {
                if (r.getComputedFlag() == ComputedFlag.LOW || r.getComputedFlag() == ComputedFlag.HIGH) {
                    abnormal++;
                } else if (r.getComputedFlag() == ComputedFlag.CRITICAL_REVIEW_REQUIRED) {
                    critical++;
                }
            }
        }
        dto.setAbnormalResultCount(abnormal);
        dto.setCriticalResultCount(critical);
        return dto;
    }

    private LabReportDetailDto mapToDetailDto(LabReport report) {
        LabReportDetailDto dto = new LabReportDetailDto();
        dto.setId(report.getId());
        dto.setPatientId(report.getPatient().getId());
        dto.setPatientName(getPatientDisplayName(report.getPatient()));
        dto.setUploadedById(report.getUploadedBy().getId());
        dto.setUploadedByEmail(report.getUploadedBy().getEmail());
        dto.setLaboratoryName(report.getLaboratoryName());
        dto.setReportIdentifier(report.getReportIdentifier());
        dto.setCollectionDate(report.getCollectionDate());
        dto.setReportDate(report.getReportDate());
        dto.setSpecimenType(report.getSpecimenType());
        dto.setStatus(report.getStatus());
        dto.setExtractionConfidence(report.getExtractionConfidence());
        dto.setOriginalFileName(report.getOriginalFileName());
        dto.setFileMimeType(report.getFileMimeType());
        dto.setSizeBytes(report.getFileSizeBytes());
        dto.setFileChecksumSha256(report.getFileChecksumSha256());
        dto.setProcessingErrorMessage(report.getProcessingErrorMessage());
        dto.setCreatedAt(report.getCreatedAt());
        dto.setUpdatedAt(report.getUpdatedAt());
        dto.setHasAnalysis(report.getAnalysis() != null);
        dto.setAnalysisId(report.getAnalysis() != null ? report.getAnalysis().getId() : null);

        List<LabTestResultDto> trDtos = new ArrayList<>();
        if (report.getTestResults() != null) {
            for (LabTestResult tr : report.getTestResults()) {
                LabTestResultDto trDto = new LabTestResultDto();
                trDto.setId(tr.getId());
                trDto.setRawTestName(tr.getRawTestName());
                trDto.setCanonicalTestCode(tr.getCanonicalTestCode());
                trDto.setLoincCode(tr.getLoincCode());
                trDto.setRawValue(tr.getRawValue());
                trDto.setNumericValue(tr.getNumericValue());
                trDto.setRawUnit(tr.getRawUnit());
                trDto.setNormalizedValue(tr.getNormalizedValue());
                trDto.setNormalizedUnit(tr.getNormalizedUnit());
                trDto.setRefRangeLow(tr.getRefRangeLow());
                trDto.setRefRangeHigh(tr.getRefRangeHigh());
                trDto.setRefRangeText(tr.getRefRangeText());
                trDto.setOriginalLabFlag(tr.getOriginalLabFlag());
                trDto.setComputedFlag(tr.getComputedFlag());
                trDto.setTestingMethod(tr.getTestingMethod());
                trDto.setManuallyCorrected(tr.isManuallyCorrected());
                trDto.setConfidenceScore(tr.getConfidenceScore());
                trDtos.add(trDto);
            }
        }
        dto.setTestResults(trDtos);
        return dto;
    }

    private String getPatientDisplayName(User patient) {
        return patientProfileRepository.findByUserId(patient.getId())
                .map(p -> p.getFirstName() + " " + p.getLastName())
                .orElse(patient.getEmail());
    }

    // Helper class for re-processing files from disk
    private static class InMemoryMultipartFile implements MultipartFile {
        private final Resource resource;
        private final String name;
        private final String contentType;

        public InMemoryMultipartFile(Resource resource, String name, String contentType) {
            this.resource = resource;
            this.name = name;
            this.contentType = contentType;
        }

        @Override
        public String getName() {
            return "file";
        }

        @Override
        public String getOriginalFilename() {
            return name;
        }

        @Override
        public String getContentType() {
            return contentType;
        }

        @Override
        public boolean isEmpty() {
            try {
                return resource.contentLength() == 0;
            } catch (Exception e) {
                return true;
            }
        }

        @Override
        public long getSize() {
            try {
                return resource.contentLength();
            } catch (Exception e) {
                return 0;
            }
        }

        @Override
        public byte[] getBytes() throws java.io.IOException {
            return resource.getInputStream().readAllBytes();
        }

        @Override
        public java.io.InputStream getInputStream() throws java.io.IOException {
            return resource.getInputStream();
        }

        @Override
        public Resource getResource() {
            return resource;
        }

        @Override
        public void transferTo(java.io.File dest) throws java.io.IOException, IllegalStateException {
            java.nio.file.Files.copy(resource.getInputStream(), dest.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
