package com.lifelink.labinsight;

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
import com.lifelink.labinsight.service.impl.LabReportServiceImpl;
import com.lifelink.user.model.Role;
import com.lifelink.user.model.User;
import com.lifelink.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LabReportServiceTest {

    @Mock
    private LabReportRepository labReportRepository;

    @Mock
    private LabTestResultRepository labTestResultRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PatientProfileRepository patientProfileRepository;

    @Mock
    private FileStorageService fileStorageService;

    @Mock
    private AiServiceClient aiServiceClient;

    private LabReportService labReportService;

    private User patientUser;
    private User otherUser;
    private User doctorUser;

    @BeforeEach
    void setUp() {
        labReportService = new LabReportServiceImpl(
                labReportRepository,
                labTestResultRepository,
                userRepository,
                patientProfileRepository,
                fileStorageService,
                aiServiceClient
        );

        patientUser = new User("patient@lifelink.org", "hash", Role.PATIENT);
        patientUser.setId(UUID.randomUUID());

        otherUser = new User("other@lifelink.org", "hash", Role.PATIENT);
        otherUser.setId(UUID.randomUUID());

        doctorUser = new User("doctor@hospital.org", "hash", Role.DOCTOR);
        doctorUser.setId(UUID.randomUUID());
    }

    @Test
    void uploadReport_Success_ExtractsAnalytesAndSetsStatusExtracted() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "cbc_report.pdf",
                "application/pdf",
                "fake-pdf".getBytes()
        );

        StoredFileInfo storedInfo = new StoredFileInfo(
                "/storage/abc.pdf",
                "cbc_report.pdf",
                "application/pdf",
                1024L,
                "a1b2c3d4e5f67890123456789abcdef0123456789abcdef0123456789abcdef0"
        );

        when(fileStorageService.storeFile(file)).thenReturn(storedInfo);
        when(labReportRepository.findByFileChecksumSha256(storedInfo.getChecksumSha256())).thenReturn(Optional.empty());

        LabReport savedReport = new LabReport(patientUser, patientUser, storedInfo.getStoragePath(),
                storedInfo.getOriginalFileName(), storedInfo.getMimeType(), storedInfo.getSizeBytes(), storedInfo.getChecksumSha256());
        savedReport.setId(UUID.randomUUID());

        when(labReportRepository.save(any(LabReport.class))).thenReturn(savedReport);

        // Mock AI extraction response
        AiExtractionResponseDto extractionDto = new AiExtractionResponseDto();
        extractionDto.setLaboratoryName("Quest Diagnostics");
        extractionDto.setReportDate(LocalDate.of(2026, 11, 20));
        extractionDto.setOverallConfidence(BigDecimal.valueOf(0.95));

        AiExtractedItemDto item1 = new AiExtractedItemDto();
        item1.setRawTestName("Hemoglobin");
        item1.setCanonicalTestCode("HEMOGLOBIN");
        item1.setRawValue("11.5");
        item1.setNumericValue(BigDecimal.valueOf(11.5));
        item1.setRawUnit("g/dL");
        item1.setComputedFlag(ComputedFlag.LOW);
        extractionDto.setItems(List.of(item1));

        when(aiServiceClient.extractReport(any(), any())).thenReturn(extractionDto);

        LabReportDetailDto detail = labReportService.uploadReport(file, null, patientUser);

        assertNotNull(detail);
        assertEquals("Quest Diagnostics", savedReport.getLaboratoryName());
        assertEquals(LabReportStatus.EXTRACTED, savedReport.getStatus());
        verify(labTestResultRepository, times(1)).saveAll(any());
    }

    @Test
    void uploadReport_DuplicateChecksum_ThrowsConflictException() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "duplicate.pdf",
                "application/pdf",
                "content".getBytes()
        );

        StoredFileInfo storedInfo = new StoredFileInfo(
                "/storage/dup.pdf",
                "duplicate.pdf",
                "application/pdf",
                500L,
                "checksum12345"
        );

        when(fileStorageService.storeFile(file)).thenReturn(storedInfo);

        LabReport existingReport = new LabReport();
        existingReport.setId(UUID.randomUUID());
        existingReport.setPatient(patientUser);

        when(labReportRepository.findByFileChecksumSha256(storedInfo.getChecksumSha256()))
                .thenReturn(Optional.of(existingReport));

        assertThrows(ConflictException.class, () ->
                labReportService.uploadReport(file, null, patientUser)
        );

        verify(fileStorageService, times(1)).deleteFile(storedInfo.getStoragePath());
    }

    @Test
    void uploadReport_UnauthorizedPatientAssociation_ThrowsForbiddenException() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "report.pdf",
                "application/pdf",
                "content".getBytes()
        );

        assertThrows(ForbiddenException.class, () ->
                labReportService.uploadReport(file, otherUser.getId(), patientUser)
        );
    }

    @Test
    void getReportById_UnauthorizedAccess_ThrowsForbiddenException() {
        UUID reportId = UUID.randomUUID();
        LabReport report = new LabReport();
        report.setId(reportId);
        report.setPatient(otherUser);

        when(labReportRepository.findById(reportId)).thenReturn(Optional.of(report));

        assertThrows(ForbiddenException.class, () ->
                labReportService.getReportById(reportId, patientUser)
        );
    }

    @Test
    void confirmResults_Success_UpdatesToVerifiedAndMarksManuallyCorrected() {
        UUID reportId = UUID.randomUUID();
        LabReport report = new LabReport();
        report.setId(reportId);
        report.setPatient(patientUser);
        report.setUploadedBy(patientUser);
        report.setStatus(LabReportStatus.EXTRACTED);

        when(labReportRepository.findById(reportId)).thenReturn(Optional.of(report));
        when(labReportRepository.save(any(LabReport.class))).thenReturn(report);

        ConfirmResultsRequest request = new ConfirmResultsRequest();
        request.setLaboratoryName("Metropolis Healthcare");

        ConfirmResultItemDto item = new ConfirmResultItemDto();
        item.setRawTestName("Platelet Count");
        item.setCanonicalTestCode("PLATELET_COUNT");
        item.setRawValue("250");
        item.setNumericValue(BigDecimal.valueOf(250));
        item.setRawUnit("10^3/uL");
        item.setComputedFlag(ComputedFlag.NORMAL);
        request.setResults(List.of(item));

        LabReportDetailDto result = labReportService.confirmResults(reportId, request, patientUser);

        assertNotNull(result);
        assertEquals(LabReportStatus.VERIFIED, report.getStatus());
        assertEquals(BigDecimal.ONE, report.getExtractionConfidence());
        verify(labTestResultRepository, times(1)).saveAll(any());
    }
}
