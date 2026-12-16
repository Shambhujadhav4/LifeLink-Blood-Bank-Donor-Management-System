package com.lifelink.labinsight.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifelink.common.exception.BadRequestException;
import com.lifelink.common.exception.ForbiddenException;
import com.lifelink.common.exception.ResourceNotFoundException;
import com.lifelink.labinsight.client.AiServiceClient;
import com.lifelink.labinsight.dto.*;
import com.lifelink.labinsight.model.*;
import com.lifelink.labinsight.repository.*;
import com.lifelink.labinsight.service.LabAnalysisService;
import com.lifelink.user.model.Role;
import com.lifelink.user.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class LabAnalysisServiceImpl implements LabAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(LabAnalysisServiceImpl.class);

    private final LabAnalysisRepository labAnalysisRepository;
    private final AnalysisFindingRepository analysisFindingRepository;
    private final ClinicianReviewRepository clinicianReviewRepository;
    private final LabReportRepository labReportRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final AiServiceClient aiServiceClient;
    private final ObjectMapper objectMapper;

    public LabAnalysisServiceImpl(
            LabAnalysisRepository labAnalysisRepository,
            AnalysisFindingRepository analysisFindingRepository,
            ClinicianReviewRepository clinicianReviewRepository,
            LabReportRepository labReportRepository,
            DoctorProfileRepository doctorProfileRepository,
            PatientProfileRepository patientProfileRepository,
            AiServiceClient aiServiceClient,
            ObjectMapper objectMapper) {
        this.labAnalysisRepository = labAnalysisRepository;
        this.analysisFindingRepository = analysisFindingRepository;
        this.clinicianReviewRepository = clinicianReviewRepository;
        this.labReportRepository = labReportRepository;
        this.doctorProfileRepository = doctorProfileRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.aiServiceClient = aiServiceClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public LabAnalysisDetailDto analyzeReport(UUID reportId, User currentUser) {
        LabReport report = labReportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratory report not found with ID: " + reportId));

        // Role authorization check (TC-13)
        if (currentUser.getRole() == Role.PATIENT || currentUser.getRole() == Role.DONOR) {
            if (!report.getPatient().getId().equals(currentUser.getId())) {
                throw new ForbiddenException("Access Denied: You do not have permission to analyze this laboratory report.");
            }
        }

        if (report.getTestResults() == null || report.getTestResults().isEmpty()) {
            throw new BadRequestException("Cannot run clinical analysis: Report contains zero extracted test results.");
        }

        // Build extracted items payload
        List<AiExtractedItemDto> items = new ArrayList<>();
        for (LabTestResult tr : report.getTestResults()) {
            AiExtractedItemDto item = new AiExtractedItemDto();
            item.setRawTestName(tr.getRawTestName());
            item.setCanonicalTestCode(tr.getCanonicalTestCode());
            item.setLoincCode(tr.getLoincCode());
            item.setRawValue(tr.getRawValue());
            item.setNumericValue(tr.getNumericValue());
            item.setRawUnit(tr.getRawUnit());
            item.setNormalizedValue(tr.getNormalizedValue());
            item.setNormalizedUnit(tr.getNormalizedUnit());
            item.setRefRangeLow(tr.getRefRangeLow());
            item.setRefRangeHigh(tr.getRefRangeHigh());
            item.setRefRangeText(tr.getRefRangeText());
            item.setOriginalLabFlag(tr.getOriginalLabFlag());
            item.setComputedFlag(tr.getComputedFlag());
            item.setTestingMethod(tr.getTestingMethod());
            item.setConfidenceScore(tr.getConfidenceScore());
            items.add(item);
        }

        AiAnalysisRequestDto aiRequest = new AiAnalysisRequestDto(
                report.getId().toString(),
                report.getPatient().getId().toString(),
                items
        );

        AiAnalysisResponseDto aiResponse = aiServiceClient.analyzeReport(aiRequest);

        // Find existing analysis or initialize new
        LabAnalysis analysis = labAnalysisRepository.findByReportId(report.getId())
                .orElseGet(LabAnalysis::new);

        analysis.setReport(report);
        analysis.setModelVersion(aiResponse.getModelVersion());
        analysis.setRulesetVersion(aiResponse.getRulesetVersion());
        analysis.setOverallRiskLevel(aiResponse.getOverallRiskLevel());
        analysis.setAbnormalCount(aiResponse.getAbnormalCount());
        analysis.setCriticalCount(aiResponse.getCriticalCount());
        analysis.setExecutiveSummaryPatient(aiResponse.getExecutiveSummaryPatient());
        analysis.setExecutiveSummaryClinician(aiResponse.getExecutiveSummaryClinician());

        analysis = labAnalysisRepository.save(analysis);

        // Clear previous findings if re-analyzing
        if (analysis.getFindings() != null && !analysis.getFindings().isEmpty()) {
            analysisFindingRepository.deleteAll(analysis.getFindings());
            analysis.getFindings().clear();
        }

        // Persist new findings
        List<AnalysisFinding> findings = new ArrayList<>();
        for (AiAnalysisFindingDto fDto : aiResponse.getFindings()) {
            AnalysisFinding finding = new AnalysisFinding();
            finding.setAnalysis(analysis);

            // Match finding to test result entity
            LabTestResult matchedResult = findMatchingTestResult(report.getTestResults(), fDto);
            finding.setTestResult(matchedResult);

            finding.setFindingType(fDto.getFindingType());
            finding.setSeverity(fDto.getSeverity() != null ? fDto.getSeverity() : FindingSeverity.MODERATE);
            finding.setInterpretationPatient(fDto.getInterpretationPatient());
            finding.setInterpretationClinician(fDto.getInterpretationClinician());
            finding.setUncertaintyNotes(fDto.getUncertaintyNotes());

            try {
                finding.setPossibleClinicalAssociations(objectMapper.writeValueAsString(fDto.getPossibleClinicalAssociations()));
                finding.setEvidenceSources(objectMapper.writeValueAsString(fDto.getEvidenceSources()));
            } catch (JsonProcessingException e) {
                finding.setPossibleClinicalAssociations("[]");
                finding.setEvidenceSources("[]");
            }

            findings.add(finding);
        }

        analysisFindingRepository.saveAll(findings);
        analysis.getFindings().addAll(findings);

        // Mark report as ANALYZED
        report.setStatus(LabReportStatus.ANALYZED);
        labReportRepository.save(report);

        return mapToDetailDto(analysis);
    }

    @Override
    @Transactional(readOnly = true)
    public LabAnalysisDetailDto getAnalysisByReportId(UUID reportId, User currentUser) {
        LabReport report = labReportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratory report not found with ID: " + reportId));

        if (currentUser.getRole() == Role.PATIENT || currentUser.getRole() == Role.DONOR) {
            if (!report.getPatient().getId().equals(currentUser.getId())) {
                throw new ForbiddenException("Access Denied: You do not have permission to view this analysis.");
            }
        }

        LabAnalysis analysis = labAnalysisRepository.findByReportId(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Clinical analysis has not yet been generated for report ID: " + reportId));

        return mapToDetailDto(analysis);
    }

    @Override
    @Transactional(readOnly = true)
    public LabAnalysisDetailDto getAnalysisById(UUID analysisId, User currentUser) {
        LabAnalysis analysis = labAnalysisRepository.findById(analysisId)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratory analysis not found with ID: " + analysisId));

        if (currentUser.getRole() == Role.PATIENT || currentUser.getRole() == Role.DONOR) {
            if (!analysis.getReport().getPatient().getId().equals(currentUser.getId())) {
                throw new ForbiddenException("Access Denied: You do not have permission to view this analysis.");
            }
        }

        return mapToDetailDto(analysis);
    }

    @Override
    public ClinicianReviewDto submitReview(UUID analysisId, SubmitReviewRequest request, User currentUser) {
        // Clinician role verification (TC-17)
        if (currentUser.getRole() != Role.DOCTOR && currentUser.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Access Denied: Only qualified medical doctors or administrators can submit clinical reviews.");
        }

        LabAnalysis analysis = labAnalysisRepository.findById(analysisId)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratory analysis not found with ID: " + analysisId));

        ClinicianReview review = new ClinicianReview();
        review.setAnalysis(analysis);
        review.setReviewer(currentUser);
        review.setReviewStatus(request.getReviewStatus());
        review.setClinicalAssessment(request.getClinicalAssessment());
        review.setRecommendationsForPatient(request.getRecommendationsForPatient());
        review.setInternalNotes(request.getInternalNotes());
        review.setReviewedAt(Instant.now());

        review = clinicianReviewRepository.save(review);
        analysis.getReviews().add(review);

        return mapToReviewDto(review);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LabAnalysisDetailDto> listPendingDoctorReviews(Pageable pageable, User currentUser) {
        if (currentUser.getRole() != Role.DOCTOR && currentUser.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Access Denied: Only medical doctors can view the clinical review queue.");
        }

        // Return analyses that have not yet received an APPROVED clinician review
        Page<LabAnalysis> page = labAnalysisRepository.findPendingReviewAnalyses(pageable);
        return page.map(this::mapToDetailDto);
    }

    private LabTestResult findMatchingTestResult(List<LabTestResult> results, AiAnalysisFindingDto finding) {
        if (results == null || results.isEmpty()) return null;
        for (LabTestResult r : results) {
            if (finding.getCanonicalTestCode() != null && finding.getCanonicalTestCode().equalsIgnoreCase(r.getCanonicalTestCode())) {
                return r;
            }
            if (finding.getTestResultName() != null && finding.getTestResultName().equalsIgnoreCase(r.getRawTestName())) {
                return r;
            }
        }
        return results.get(0); // Fallback to first test result in report
    }

    private LabAnalysisDetailDto mapToDetailDto(LabAnalysis analysis) {
        LabAnalysisDetailDto dto = new LabAnalysisDetailDto();
        dto.setId(analysis.getId());
        dto.setReportId(analysis.getReport().getId());
        dto.setPatientId(analysis.getReport().getPatient().getId());
        dto.setPatientName(getPatientDisplayName(analysis.getReport().getPatient()));
        dto.setLaboratoryName(analysis.getReport().getLaboratoryName());
        dto.setCollectionDate(analysis.getReport().getCollectionDate());
        dto.setReportDate(analysis.getReport().getReportDate());
        dto.setModelVersion(analysis.getModelVersion());
        dto.setRulesetVersion(analysis.getRulesetVersion());
        dto.setOverallRiskLevel(analysis.getOverallRiskLevel());
        dto.setAbnormalCount(analysis.getAbnormalCount());
        dto.setCriticalCount(analysis.getCriticalCount());
        dto.setExecutiveSummaryPatient(analysis.getExecutiveSummaryPatient());
        dto.setExecutiveSummaryClinician(analysis.getExecutiveSummaryClinician());
        dto.setCreatedAt(analysis.getCreatedAt());

        // Map Findings
        List<AnalysisFindingDto> fDtos = new ArrayList<>();
        if (analysis.getFindings() != null) {
            for (AnalysisFinding f : analysis.getFindings()) {
                AnalysisFindingDto fDto = new AnalysisFindingDto();
                fDto.setId(f.getId());
                if (f.getTestResult() != null) {
                    fDto.setTestResultId(f.getTestResult().getId());
                    fDto.setTestResultName(f.getTestResult().getRawTestName());
                    fDto.setCanonicalTestCode(f.getTestResult().getCanonicalTestCode());
                    fDto.setLoincCode(f.getTestResult().getLoincCode());
                    fDto.setMeasuredValue(f.getTestResult().getRawValue());
                    fDto.setUnit(f.getTestResult().getRawUnit());
                }
                fDto.setFindingType(f.getFindingType());
                fDto.setSeverity(f.getSeverity());
                fDto.setInterpretationPatient(f.getInterpretationPatient());
                fDto.setInterpretationClinician(f.getInterpretationClinician());
                fDto.setUncertaintyNotes(f.getUncertaintyNotes());

                // Deserialize JSON fields
                fDto.setPossibleClinicalAssociations(deserializeList(f.getPossibleClinicalAssociations(), new TypeReference<>() {}));
                fDto.setEvidenceSources(deserializeList(f.getEvidenceSources(), new TypeReference<>() {}));

                fDtos.add(fDto);
            }
        }
        dto.setFindings(fDtos);

        // Map Reviews
        List<ClinicianReviewDto> rDtos = new ArrayList<>();
        if (analysis.getReviews() != null) {
            for (ClinicianReview r : analysis.getReviews()) {
                rDtos.add(mapToReviewDto(r));
            }
        }
        dto.setReviews(rDtos);

        return dto;
    }

    private ClinicianReviewDto mapToReviewDto(ClinicianReview review) {
        ClinicianReviewDto dto = new ClinicianReviewDto();
        dto.setId(review.getId());
        dto.setAnalysisId(review.getAnalysis().getId());
        dto.setReviewerId(review.getReviewer().getId());

        // Resolve doctor profile metadata
        Optional<DoctorProfile> profile = doctorProfileRepository.findByUserId(review.getReviewer().getId());
        if (profile.isPresent()) {
            dto.setReviewerName("Dr. " + profile.get().getFirstName() + " " + profile.get().getLastName());
            dto.setMedicalLicenseNumber(profile.get().getMedicalLicenseNumber());
        } else {
            dto.setReviewerName(review.getReviewer().getEmail());
            dto.setMedicalLicenseNumber("N/A");
        }

        dto.setReviewStatus(review.getReviewStatus());
        dto.setClinicalAssessment(review.getClinicalAssessment());
        dto.setRecommendationsForPatient(review.getRecommendationsForPatient());
        dto.setInternalNotes(review.getInternalNotes());
        dto.setReviewedAt(review.getReviewedAt());
        dto.setCreatedAt(review.getCreatedAt());

        return dto;
    }

    private <T> List<T> deserializeList(String json, TypeReference<List<T>> typeRef) {
        if (json == null || json.isBlank()) return new ArrayList<>();
        try {
            return objectMapper.readValue(json, typeRef);
        } catch (JsonProcessingException e) {
            return new ArrayList<>();
        }
    }

    private String getPatientDisplayName(User patient) {
        return patientProfileRepository.findByUserId(patient.getId())
                .map(p -> p.getFirstName() + " " + p.getLastName())
                .orElse(patient.getEmail());
    }
}
