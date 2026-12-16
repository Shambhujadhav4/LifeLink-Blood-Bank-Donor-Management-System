package com.lifelink.labinsight.controller;

import com.lifelink.common.response.ApiResponse;
import com.lifelink.common.response.PageResponse;
import com.lifelink.labinsight.dto.ConfirmResultsRequest;
import com.lifelink.labinsight.dto.LabReportDetailDto;
import com.lifelink.labinsight.dto.LabReportSummaryDto;
import com.lifelink.labinsight.model.LabReportStatus;
import com.lifelink.labinsight.service.LabReportService;
import com.lifelink.user.model.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/lab-reports")
@Tag(name = "LabInsight AI — Laboratory Reports", description = "Endpoints for uploading, viewing, verifying, and managing diagnostic laboratory reports.")
public class LabReportController {

    private final LabReportService labReportService;

    public LabReportController(LabReportService labReportService) {
        this.labReportService = labReportService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload Laboratory Report", description = "Uploads a PDF or image blood report, stores securely in private storage, and extracts structured test results via AI.")
    public ResponseEntity<ApiResponse<LabReportDetailDto>> uploadReport(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "patientId", required = false) UUID patientId,
            @AuthenticationPrincipal User currentUser) {

        LabReportDetailDto response = labReportService.uploadReport(file, patientId, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Laboratory report uploaded and extracted successfully.", response));
    }

    @GetMapping
    @Operation(summary = "List Laboratory Reports", description = "Retrieves a paginated list of laboratory reports filtered by patient or status.")
    public ResponseEntity<ApiResponse<PageResponse<LabReportSummaryDto>>> listReports(
            @RequestParam(value = "patientId", required = false) UUID patientId,
            @RequestParam(value = "status", required = false) LabReportStatus status,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal User currentUser) {

        Page<LabReportSummaryDto> page = labReportService.listReports(patientId, status, pageable, currentUser);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.of(page)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Report Details", description = "Retrieves full report metadata along with extracted/verified test results.")
    public ResponseEntity<ApiResponse<LabReportDetailDto>> getReportById(
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {

        LabReportDetailDto report = labReportService.getReportById(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success(report));
    }

    @GetMapping("/{id}/file")
    @Operation(summary = "Download / View Original Report File", description = "Securely streams the original report PDF or image file for authenticated users with permission.")
    public ResponseEntity<Resource> getReportFile(
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {

        Resource resource = labReportService.getReportFileResource(id, currentUser);
        String mimeType = labReportService.getReportFileMimeType(id, currentUser);
        String filename = labReportService.getReportOriginalFileName(id, currentUser);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(mimeType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(resource);
    }

    @PutMapping("/{id}/results")
    @Operation(summary = "Confirm / Correct Test Results (Human-in-the-Loop)", description = "Allows user or doctor to review, edit, and confirm extracted test names, values, units, and reference ranges.")
    public ResponseEntity<ApiResponse<LabReportDetailDto>> confirmResults(
            @PathVariable UUID id,
            @Valid @RequestBody ConfirmResultsRequest request,
            @AuthenticationPrincipal User currentUser) {

        LabReportDetailDto confirmed = labReportService.confirmResults(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Laboratory test results confirmed successfully.", confirmed));
    }

    @PostMapping("/{id}/reprocess")
    @Operation(summary = "Reprocess Laboratory Report", description = "Triggers a re-run of AI document extraction for a report.")
    public ResponseEntity<ApiResponse<LabReportDetailDto>> reprocessReport(
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {

        LabReportDetailDto reprocessed = labReportService.reprocessReport(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Laboratory report reprocessed successfully.", reprocessed));
    }
}
