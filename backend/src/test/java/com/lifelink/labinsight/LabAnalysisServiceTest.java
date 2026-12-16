package com.lifelink.labinsight;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.lifelink.common.exception.BadRequestException;
import com.lifelink.common.exception.ForbiddenException;
import com.lifelink.labinsight.client.AiServiceClient;
import com.lifelink.labinsight.dto.*;
import com.lifelink.labinsight.model.*;
import com.lifelink.labinsight.repository.*;
import com.lifelink.labinsight.service.LabAnalysisService;
import com.lifelink.labinsight.service.impl.LabAnalysisServiceImpl;
import com.lifelink.user.model.Role;
import com.lifelink.user.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LabAnalysisServiceTest {

    @Mock
    private LabAnalysisRepository labAnalysisRepository;

    @Mock
    private AnalysisFindingRepository analysisFindingRepository;

    @Mock
    private ClinicianReviewRepository clinicianReviewRepository;

    @Mock
    private LabReportRepository labReportRepository;

    @Mock
    private DoctorProfileRepository doctorProfileRepository;

    @Mock
    private PatientProfileRepository patientProfileRepository;

    @Mock
    private AiServiceClient aiServiceClient;

    private LabAnalysisService labAnalysisService;
    private ObjectMapper objectMapper;

    private User patientUser;
    private User otherPatient;
    private User doctorUser;
    private LabReport labReport;
    private LabTestResult testResultHb;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        labAnalysisService = new LabAnalysisServiceImpl(
                labAnalysisRepository,
                analysisFindingRepository,
                clinicianReviewRepository,
                labReportRepository,
                doctorProfileRepository,
                patientProfileRepository,
                aiServiceClient,
                objectMapper
        );

        patientUser = new User("patient@lifelink.org", "hash", Role.PATIENT);
        patientUser.setId(UUID.randomUUID());

        otherPatient = new User("other@lifelink.org", "hash", Role.PATIENT);
        otherPatient.setId(UUID.randomUUID());

        doctorUser = new User("dr.smith@hospital.org", "hash", Role.DOCTOR);
        doctorUser.setId(UUID.randomUUID());

        labReport = new LabReport();
        labReport.setId(UUID.randomUUID());
        labReport.setPatient(patientUser);
        labReport.setLaboratoryName("Metropolis Diagnostics");
        labReport.setStatus(LabReportStatus.VERIFIED);

        testResultHb = new LabTestResult();
        testResultHb.setId(UUID.randomUUID());
        testResultHb.setReport(labReport);
        testResultHb.setRawTestName("Hemoglobin");
        testResultHb.setCanonicalTestCode("HEMOGLOBIN");
        testResultHb.setLoincCode("718-7");
        testResultHb.setRawValue("10.5");
        testResultHb.setNumericValue(BigDecimal.valueOf(10.5));
        testResultHb.setRawUnit("g/dL");
        testResultHb.setComputedFlag(ComputedFlag.LOW);

        labReport.setTestResults(new ArrayList<>(List.of(testResultHb)));
    }

    @Test
    void analyzeReport_Success_GeneratesFindingsAndUpdatesReportToAnalyzed() {
        when(labReportRepository.findById(labReport.getId())).thenReturn(Optional.of(labReport));

        AiAnalysisResponseDto aiResponse = new AiAnalysisResponseDto();
        aiResponse.setModelVersion("1.0.0");
        aiResponse.setRulesetVersion("1.0.0");
        aiResponse.setOverallRiskLevel(AnalysisRiskLevel.ATTENTION_REQUIRED);
        aiResponse.setAbnormalCount(1);
        aiResponse.setCriticalCount(0);
        aiResponse.setExecutiveSummaryPatient("Low hemoglobin level identified.");
        aiResponse.setExecutiveSummaryClinician("Microcytic anemia pattern possible; correlates with low hemoglobin.");

        AiAnalysisFindingDto findingDto = new AiAnalysisFindingDto();
        findingDto.setTestResultName("Hemoglobin");
        findingDto.setCanonicalTestCode("HEMOGLOBIN");
        findingDto.setFindingType("LOW_HEMOGLOBIN");
        findingDto.setSeverity(FindingSeverity.MODERATE);
        findingDto.setInterpretationPatient("Your hemoglobin is below standard reference range.");
        findingDto.setInterpretationClinician("Hypochromic microcytic pattern recommended for serum ferritin correlation.");
        findingDto.setPossibleClinicalAssociations(List.of("Iron deficiency anemia", "Blood loss"));
        aiResponse.setFindings(List.of(findingDto));

        when(aiServiceClient.analyzeReport(any())).thenReturn(aiResponse);

        when(labAnalysisRepository.findByReportId(labReport.getId())).thenReturn(Optional.empty());
        when(labAnalysisRepository.save(any(LabAnalysis.class))).thenAnswer(invocation -> {
            LabAnalysis a = invocation.getArgument(0);
            a.setId(UUID.randomUUID());
            return a;
        });

        LabAnalysisDetailDto response = labAnalysisService.analyzeReport(labReport.getId(), patientUser);

        assertNotNull(response);
        assertEquals(AnalysisRiskLevel.ATTENTION_REQUIRED, response.getOverallRiskLevel());
        assertEquals(1, response.getAbnormalCount());
        assertEquals("Low hemoglobin level identified.", response.getExecutiveSummaryPatient());
        assertEquals("718-7", response.getFindings().get(0).getLoincCode());
        assertEquals(LabReportStatus.ANALYZED, labReport.getStatus());

        verify(analysisFindingRepository, times(1)).saveAll(any());
        verify(labReportRepository, times(1)).save(labReport);
    }

    @Test
    void analyzeReport_EmptyResults_ThrowsBadRequestException() {
        labReport.setTestResults(new ArrayList<>());
        when(labReportRepository.findById(labReport.getId())).thenReturn(Optional.of(labReport));

        assertThrows(BadRequestException.class, () ->
                labAnalysisService.analyzeReport(labReport.getId(), patientUser)
        );
    }

    @Test
    void analyzeReport_UnauthorizedAccess_ThrowsForbiddenException() {
        when(labReportRepository.findById(labReport.getId())).thenReturn(Optional.of(labReport));

        // otherPatient tries to analyze patientUser's report
        assertThrows(ForbiddenException.class, () ->
                labAnalysisService.analyzeReport(labReport.getId(), otherPatient)
        );
    }

    @Test
    void submitReview_Doctor_Success() {
        UUID analysisId = UUID.randomUUID();
        LabAnalysis analysis = new LabAnalysis();
        analysis.setId(analysisId);
        analysis.setReport(labReport);

        when(labAnalysisRepository.findById(analysisId)).thenReturn(Optional.of(analysis));

        DoctorProfile docProfile = new DoctorProfile();
        docProfile.setFirstName("Sarah");
        docProfile.setLastName("Smith");
        docProfile.setMedicalLicenseNumber("MD-99824");
        when(doctorProfileRepository.findByUserId(doctorUser.getId())).thenReturn(Optional.of(docProfile));

        when(clinicianReviewRepository.save(any(ClinicianReview.class))).thenAnswer(invocation -> {
            ClinicianReview r = invocation.getArgument(0);
            r.setId(UUID.randomUUID());
            return r;
        });

        SubmitReviewRequest request = new SubmitReviewRequest(
                ReviewStatus.APPROVED,
                "Mild microcytic anemia verified. Recommend CBC retest in 60 days.",
                "Increase dietary iron intake and schedule a follow-up consultation.",
                "Patient advised."
        );

        ClinicianReviewDto reviewDto = labAnalysisService.submitReview(analysisId, request, doctorUser);

        assertNotNull(reviewDto);
        assertEquals(ReviewStatus.APPROVED, reviewDto.getReviewStatus());
        assertEquals("Dr. Sarah Smith", reviewDto.getReviewerName());
        assertEquals("MD-99824", reviewDto.getMedicalLicenseNumber());
        assertEquals("Mild microcytic anemia verified. Recommend CBC retest in 60 days.", reviewDto.getClinicalAssessment());

        verify(clinicianReviewRepository, times(1)).save(any(ClinicianReview.class));
    }

    @Test
    void submitReview_NonDoctorRole_ThrowsForbiddenException() {
        UUID analysisId = UUID.randomUUID();
        SubmitReviewRequest request = new SubmitReviewRequest(
                ReviewStatus.APPROVED,
                "Assessment by non-doctor",
                "None",
                "None"
        );

        // patientUser cannot submit clinical review (TC-17)
        assertThrows(ForbiddenException.class, () ->
                labAnalysisService.submitReview(analysisId, request, patientUser)
        );
    }
}
