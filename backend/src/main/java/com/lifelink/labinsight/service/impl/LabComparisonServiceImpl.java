package com.lifelink.labinsight.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifelink.common.exception.BadRequestException;
import com.lifelink.common.exception.ForbiddenException;
import com.lifelink.common.exception.ResourceNotFoundException;
import com.lifelink.labinsight.client.AiServiceClient;
import com.lifelink.labinsight.dto.*;
import com.lifelink.labinsight.model.LabComparison;
import com.lifelink.labinsight.model.LabReport;
import com.lifelink.labinsight.model.LabTestResult;
import com.lifelink.labinsight.repository.LabComparisonRepository;
import com.lifelink.labinsight.repository.LabReportRepository;
import com.lifelink.labinsight.repository.PatientProfileRepository;
import com.lifelink.labinsight.service.LabComparisonService;
import com.lifelink.user.model.Role;
import com.lifelink.user.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class LabComparisonServiceImpl implements LabComparisonService {

    private static final Logger log = LoggerFactory.getLogger(LabComparisonServiceImpl.class);

    private final LabComparisonRepository labComparisonRepository;
    private final LabReportRepository labReportRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final AiServiceClient aiServiceClient;
    private final ObjectMapper objectMapper;

    public LabComparisonServiceImpl(
            LabComparisonRepository labComparisonRepository,
            LabReportRepository labReportRepository,
            PatientProfileRepository patientProfileRepository,
            AiServiceClient aiServiceClient,
            ObjectMapper objectMapper) {
        this.labComparisonRepository = labComparisonRepository;
        this.labReportRepository = labReportRepository;
        this.patientProfileRepository = patientProfileRepository;
        this.aiServiceClient = aiServiceClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public LabComparisonResponseDto compareReports(CompareReportsRequest request, User currentUser) {
        if (request.getBaselineReportId().equals(request.getComparativeReportId())) {
            throw new BadRequestException("Cannot compare a laboratory report with itself. Please select two distinct reports.");
        }

        LabReport baseline = labReportRepository.findById(request.getBaselineReportId())
                .orElseThrow(() -> new ResourceNotFoundException("Baseline laboratory report not found with ID: " + request.getBaselineReportId()));

        LabReport comparative = labReportRepository.findById(request.getComparativeReportId())
                .orElseThrow(() -> new ResourceNotFoundException("Comparative laboratory report not found with ID: " + request.getComparativeReportId()));

        // Cross-patient boundary check
        if (!baseline.getPatient().getId().equals(comparative.getPatient().getId())) {
            throw new BadRequestException("Cross-laboratory comparisons are strictly limited to reports of the same patient.");
        }

        User patient = baseline.getPatient();

        // Role authorization check (TC-13)
        if (currentUser.getRole() == Role.PATIENT || currentUser.getRole() == Role.DONOR) {
            if (!patient.getId().equals(currentUser.getId())) {
                throw new ForbiddenException("Access Denied: You can only compare your own laboratory reports.");
            }
        }

        // Build payloads for AI Service comparator
        List<Map<String, Object>> baseItems = mapResultsToAiPayload(baseline);
        List<Map<String, Object>> compItems = mapResultsToAiPayload(comparative);

        AiComparisonRequestDto aiRequest = new AiComparisonRequestDto(
                baseline.getId().toString(),
                comparative.getId().toString(),
                baseItems,
                compItems
        );

        AiComparisonResponseDto aiResponse = aiServiceClient.compareReports(aiRequest);

        // Serialize results to JSON
        String matchingDeltaJson;
        String significantDiscrepanciesJson;
        try {
            matchingDeltaJson = objectMapper.writeValueAsString(aiResponse.getMatchingTestsDelta());
            significantDiscrepanciesJson = objectMapper.writeValueAsString(aiResponse.getSignificantDiscrepancies());
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize comparison delta to JSON: {}", e.getMessage());
            matchingDeltaJson = "[]";
            significantDiscrepanciesJson = "[]";
        }

        // Find existing or create new LabComparison
        LabComparison comparison = labComparisonRepository
                .findByBaselineReportIdAndComparativeReportId(baseline.getId(), comparative.getId())
                .orElseGet(LabComparison::new);

        comparison.setPatient(patient);
        comparison.setBaselineReport(baseline);
        comparison.setComparativeReport(comparative);
        comparison.setMatchingTestsCount(aiResponse.getMatchingTestsCount());
        comparison.setMatchingTestsDelta(matchingDeltaJson);
        comparison.setSignificantDiscrepancies(significantDiscrepanciesJson);
        comparison.setClinicalDivergenceSummary(aiResponse.getClinicalDivergenceSummary());

        comparison = labComparisonRepository.save(comparison);

        return mapToDetailDto(comparison, baseline, comparative, aiResponse.getMatchingTestsDelta(), aiResponse.getSignificantDiscrepancies());
    }

    @Override
    @Transactional(readOnly = true)
    public LabComparisonResponseDto getComparisonById(UUID comparisonId, User currentUser) {
        LabComparison comparison = labComparisonRepository.findById(comparisonId)
                .orElseThrow(() -> new ResourceNotFoundException("Laboratory comparison not found with ID: " + comparisonId));

        if (currentUser.getRole() == Role.PATIENT || currentUser.getRole() == Role.DONOR) {
            if (!comparison.getPatient().getId().equals(currentUser.getId())) {
                throw new ForbiddenException("Access Denied: You do not have permission to view this comparison.");
            }
        }

        List<TestComparisonItemDto> deltas = deserializeList(comparison.getMatchingTestsDelta(), new TypeReference<>() {});
        List<String> discrepancies = deserializeList(comparison.getSignificantDiscrepancies(), new TypeReference<>() {});

        return mapToDetailDto(comparison, comparison.getBaselineReport(), comparison.getComparativeReport(), deltas, discrepancies);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LabComparisonSummaryDto> listComparisons(UUID patientId, Pageable pageable, User currentUser) {
        UUID effectivePatientId;
        if (currentUser.getRole() == Role.PATIENT || currentUser.getRole() == Role.DONOR) {
            effectivePatientId = currentUser.getId();
        } else {
            effectivePatientId = patientId;
        }

        Page<LabComparison> page;
        if (effectivePatientId != null) {
            page = labComparisonRepository.findByPatientId(effectivePatientId, pageable);
        } else {
            page = labComparisonRepository.findAll(pageable);
        }

        return page.map(this::mapToSummaryDto);
    }

    private List<Map<String, Object>> mapResultsToAiPayload(LabReport report) {
        List<Map<String, Object>> items = new ArrayList<>();
        if (report.getTestResults() != null) {
            for (LabTestResult tr : report.getTestResults()) {
                Map<String, Object> map = new HashMap<>();
                map.put("raw_test_name", tr.getRawTestName());
                map.put("canonical_test_code", tr.getCanonicalTestCode());
                map.put("loinc_code", tr.getLoincCode());
                map.put("numeric_value", tr.getNumericValue());
                map.put("raw_unit", tr.getRawUnit());
                map.put("normalized_value", tr.getNormalizedValue());
                map.put("normalized_unit", tr.getNormalizedUnit());
                map.put("ref_range_low", tr.getRefRangeLow());
                map.put("ref_range_high", tr.getRefRangeHigh());
                map.put("ref_range_text", tr.getRefRangeText());
                map.put("collection_date", report.getCollectionDate() != null ? report.getCollectionDate().toString() : null);
                items.add(map);
            }
        }
        return items;
    }

    private LabComparisonResponseDto mapToDetailDto(
            LabComparison comparison,
            LabReport baseline,
            LabReport comparative,
            List<TestComparisonItemDto> deltas,
            List<String> discrepancies) {

        LabComparisonResponseDto dto = new LabComparisonResponseDto();
        dto.setId(comparison.getId());
        dto.setPatientId(comparison.getPatient().getId());
        dto.setPatientName(getPatientDisplayName(comparison.getPatient()));

        dto.setBaselineReportId(baseline.getId());
        dto.setBaselineLaboratoryName(baseline.getLaboratoryName());
        dto.setBaselineCollectionDate(baseline.getCollectionDate());

        dto.setComparativeReportId(comparative.getId());
        dto.setComparativeLaboratoryName(comparative.getLaboratoryName());
        dto.setComparativeCollectionDate(comparative.getCollectionDate());

        dto.setMatchingTestsCount(comparison.getMatchingTestsCount());
        dto.setMatchingTestsDelta(deltas);
        dto.setSignificantDiscrepancies(discrepancies);
        dto.setClinicalDivergenceSummary(comparison.getClinicalDivergenceSummary());
        dto.setCreatedAt(comparison.getCreatedAt());

        return dto;
    }

    private LabComparisonSummaryDto mapToSummaryDto(LabComparison comparison) {
        LabComparisonSummaryDto dto = new LabComparisonSummaryDto();
        dto.setId(comparison.getId());
        dto.setPatientId(comparison.getPatient().getId());

        if (comparison.getBaselineReport() != null) {
            dto.setBaselineReportId(comparison.getBaselineReport().getId());
            dto.setBaselineLaboratoryName(comparison.getBaselineReport().getLaboratoryName());
            dto.setBaselineCollectionDate(comparison.getBaselineReport().getCollectionDate());
        }

        if (comparison.getComparativeReport() != null) {
            dto.setComparativeReportId(comparison.getComparativeReport().getId());
            dto.setComparativeLaboratoryName(comparison.getComparativeReport().getLaboratoryName());
            dto.setComparativeCollectionDate(comparison.getComparativeReport().getCollectionDate());
        }

        dto.setMatchingTestsCount(comparison.getMatchingTestsCount());

        List<String> disc = deserializeList(comparison.getSignificantDiscrepancies(), new TypeReference<>() {});
        dto.setSignificantDiscrepanciesCount(disc != null ? disc.size() : 0);
        dto.setCreatedAt(comparison.getCreatedAt());

        return dto;
    }

    private <T> List<T> deserializeList(String json, TypeReference<List<T>> typeRef) {
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }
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
