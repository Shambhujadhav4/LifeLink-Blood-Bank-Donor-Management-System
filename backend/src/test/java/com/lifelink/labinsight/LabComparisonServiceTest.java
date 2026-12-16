package com.lifelink.labinsight;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.lifelink.common.exception.BadRequestException;
import com.lifelink.common.exception.ForbiddenException;
import com.lifelink.labinsight.client.AiServiceClient;
import com.lifelink.labinsight.dto.*;
import com.lifelink.labinsight.model.*;
import com.lifelink.labinsight.repository.LabComparisonRepository;
import com.lifelink.labinsight.repository.LabReportRepository;
import com.lifelink.labinsight.repository.PatientProfileRepository;
import com.lifelink.labinsight.service.LabComparisonService;
import com.lifelink.labinsight.service.impl.LabComparisonServiceImpl;
import com.lifelink.user.model.Role;
import com.lifelink.user.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LabComparisonServiceTest {

    @Mock
    private LabComparisonRepository labComparisonRepository;

    @Mock
    private LabReportRepository labReportRepository;

    @Mock
    private PatientProfileRepository patientProfileRepository;

    @Mock
    private AiServiceClient aiServiceClient;

    private LabComparisonService labComparisonService;
    private ObjectMapper objectMapper;

    private User patientA;
    private User patientB;
    private LabReport baselineReport;
    private LabReport comparativeReport;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        labComparisonService = new LabComparisonServiceImpl(
                labComparisonRepository,
                labReportRepository,
                patientProfileRepository,
                aiServiceClient,
                objectMapper
        );

        patientA = new User("patient.a@lifelink.org", "hash", Role.PATIENT);
        patientA.setId(UUID.randomUUID());

        patientB = new User("patient.b@lifelink.org", "hash", Role.PATIENT);
        patientB.setId(UUID.randomUUID());

        baselineReport = new LabReport();
        baselineReport.setId(UUID.randomUUID());
        baselineReport.setPatient(patientA);
        baselineReport.setLaboratoryName("Quest Diagnostics");
        baselineReport.setCollectionDate(LocalDate.of(2026, 10, 15));

        comparativeReport = new LabReport();
        comparativeReport.setId(UUID.randomUUID());
        comparativeReport.setPatient(patientA);
        comparativeReport.setLaboratoryName("LabCorp");
        comparativeReport.setCollectionDate(LocalDate.of(2026, 11, 20));
    }

    @Test
    void compareReports_Success_ComputesDeltasAndSavesComparison() {
        when(labReportRepository.findById(baselineReport.getId())).thenReturn(Optional.of(baselineReport));
        when(labReportRepository.findById(comparativeReport.getId())).thenReturn(Optional.of(comparativeReport));

        AiComparisonResponseDto aiResponse = new AiComparisonResponseDto();
        aiResponse.setMatchingTestsCount(2);

        TestComparisonItemDto delta1 = new TestComparisonItemDto();
        delta1.setCanonicalTestCode("HEMOGLOBIN");
        delta1.setDisplayName("Hemoglobin");
        delta1.setBaselineValue(BigDecimal.valueOf(13.5));
        delta1.setBaselineUnit("g/dL");
        delta1.setComparativeValue(BigDecimal.valueOf(11.2));
        delta1.setComparativeUnit("g/dL");
        delta1.setAbsoluteChange(BigDecimal.valueOf(-2.3));
        delta1.setPercentageChange(BigDecimal.valueOf(-17.04));
        delta1.setStatisticallySignificant(false);

        aiResponse.setMatchingTestsDelta(List.of(delta1));
        aiResponse.setSignificantDiscrepancies(List.of());
        aiResponse.setClinicalDivergenceSummary("Mild hemoglobin variation noted.");

        when(aiServiceClient.compareReports(any())).thenReturn(aiResponse);

        LabComparison savedComparison = new LabComparison();
        savedComparison.setId(UUID.randomUUID());
        savedComparison.setPatient(patientA);
        savedComparison.setBaselineReport(baselineReport);
        savedComparison.setComparativeReport(comparativeReport);
        savedComparison.setMatchingTestsCount(2);

        when(labComparisonRepository.findByBaselineReportIdAndComparativeReportId(baselineReport.getId(), comparativeReport.getId()))
                .thenReturn(Optional.empty());
        when(labComparisonRepository.save(any(LabComparison.class))).thenAnswer(invocation -> {
            LabComparison c = invocation.getArgument(0);
            c.setId(UUID.randomUUID());
            return c;
        });

        CompareReportsRequest request = new CompareReportsRequest(
                patientA.getId(),
                baselineReport.getId(),
                comparativeReport.getId()
        );

        LabComparisonResponseDto response = labComparisonService.compareReports(request, patientA);

        assertNotNull(response);
        assertEquals(2, response.getMatchingTestsCount());
        assertEquals(baselineReport.getId(), response.getBaselineReportId());
        assertEquals(comparativeReport.getId(), response.getComparativeReportId());
        assertEquals("Mild hemoglobin variation noted.", response.getClinicalDivergenceSummary());

        verify(labComparisonRepository, times(1)).save(any(LabComparison.class));
    }

    @Test
    void compareReports_SameReport_ThrowsBadRequestException() {
        CompareReportsRequest request = new CompareReportsRequest(
                patientA.getId(),
                baselineReport.getId(),
                baselineReport.getId()
        );

        assertThrows(BadRequestException.class, () ->
                labComparisonService.compareReports(request, patientA)
        );
    }

    @Test
    void compareReports_DifferentPatients_ThrowsBadRequestException() {
        comparativeReport.setPatient(patientB);

        when(labReportRepository.findById(baselineReport.getId())).thenReturn(Optional.of(baselineReport));
        when(labReportRepository.findById(comparativeReport.getId())).thenReturn(Optional.of(comparativeReport));

        CompareReportsRequest request = new CompareReportsRequest(
                patientA.getId(),
                baselineReport.getId(),
                comparativeReport.getId()
        );

        assertThrows(BadRequestException.class, () ->
                labComparisonService.compareReports(request, patientA)
        );
    }

    @Test
    void compareReports_UnauthorizedUser_ThrowsForbiddenException() {
        when(labReportRepository.findById(baselineReport.getId())).thenReturn(Optional.of(baselineReport));
        when(labReportRepository.findById(comparativeReport.getId())).thenReturn(Optional.of(comparativeReport));

        CompareReportsRequest request = new CompareReportsRequest(
                patientA.getId(),
                baselineReport.getId(),
                comparativeReport.getId()
        );

        // patientB attempts to compare patientA's reports
        assertThrows(ForbiddenException.class, () ->
                labComparisonService.compareReports(request, patientB)
        );
    }

    @Test
    void getComparisonById_Unauthorized_ThrowsForbiddenException() {
        UUID comparisonId = UUID.randomUUID();
        LabComparison comparison = new LabComparison();
        comparison.setId(comparisonId);
        comparison.setPatient(patientA);

        when(labComparisonRepository.findById(comparisonId)).thenReturn(Optional.of(comparison));

        assertThrows(ForbiddenException.class, () ->
                labComparisonService.getComparisonById(comparisonId, patientB)
        );
    }
}
