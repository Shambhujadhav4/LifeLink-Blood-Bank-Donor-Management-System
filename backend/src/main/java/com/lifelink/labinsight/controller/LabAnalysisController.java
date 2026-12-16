package com.lifelink.labinsight.controller;

import com.lifelink.common.response.ApiResponse;
import com.lifelink.common.response.PageResponse;
import com.lifelink.labinsight.dto.ClinicianReviewDto;
import com.lifelink.labinsight.dto.LabAnalysisDetailDto;
import com.lifelink.labinsight.dto.SubmitReviewRequest;
import com.lifelink.labinsight.service.LabAnalysisService;
import com.lifelink.user.model.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@Tag(name = "LabInsight AI — Clinical Analysis & Doctor Review", description = "Endpoints for generating non-diagnostic evidence-grounded interpretations and conducting formal physician reviews.")
public class LabAnalysisController {

    private final LabAnalysisService labAnalysisService;

    public LabAnalysisController(LabAnalysisService labAnalysisService) {
        this.labAnalysisService = labAnalysisService;
    }

    @PostMapping("/api/v1/lab-reports/{reportId}/analyze")
    @Operation(summary = "Generate Clinical Analysis", description = "Evaluates confirmed laboratory results against deterministic rules, longitudinal deltas, and evidence-based RAG corpus.")
    public ResponseEntity<ApiResponse<LabAnalysisDetailDto>> analyzeReport(
            @PathVariable UUID reportId,
            @AuthenticationPrincipal User currentUser) {

        LabAnalysisDetailDto analysis = labAnalysisService.analyzeReport(reportId, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Laboratory report analyzed successfully.", analysis));
    }

    @GetMapping("/api/v1/lab-reports/{reportId}/analysis")
    @Operation(summary = "Get Analysis by Report ID", description = "Retrieves clinical findings, dual patient-clinician summaries, and evidence citations for a report.")
    public ResponseEntity<ApiResponse<LabAnalysisDetailDto>> getAnalysisByReportId(
            @PathVariable UUID reportId,
            @AuthenticationPrincipal User currentUser) {

        LabAnalysisDetailDto analysis = labAnalysisService.getAnalysisByReportId(reportId, currentUser);
        return ResponseEntity.ok(ApiResponse.success(analysis));
    }

    @GetMapping("/api/v1/lab-analyses/{analysisId}")
    @Operation(summary = "Get Analysis by Analysis ID", description = "Retrieves specific laboratory analysis detail.")
    public ResponseEntity<ApiResponse<LabAnalysisDetailDto>> getAnalysisById(
            @PathVariable UUID analysisId,
            @AuthenticationPrincipal User currentUser) {

        LabAnalysisDetailDto analysis = labAnalysisService.getAnalysisById(analysisId, currentUser);
        return ResponseEntity.ok(ApiResponse.success(analysis));
    }

    @PostMapping("/api/v1/lab-analyses/{analysisId}/review")
    @Operation(summary = "Submit Doctor Review & Assessment", description = "Allows a licensed physician to record their formal clinical assessment, patient recommendations, and review status.")
    public ResponseEntity<ApiResponse<ClinicianReviewDto>> submitReview(
            @PathVariable UUID analysisId,
            @Valid @RequestBody SubmitReviewRequest request,
            @AuthenticationPrincipal User currentUser) {

        ClinicianReviewDto review = labAnalysisService.submitReview(analysisId, request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Clinician review recorded successfully.", review));
    }

    @GetMapping("/api/v1/lab-analyses/reviews/pending")
    @Operation(summary = "List Pending Clinical Reviews", description = "Retrieves paginated queue of laboratory analyses awaiting clinician verification.")
    public ResponseEntity<ApiResponse<PageResponse<LabAnalysisDetailDto>>> listPendingReviews(
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal User currentUser) {

        Page<LabAnalysisDetailDto> page = labAnalysisService.listPendingDoctorReviews(pageable, currentUser);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.of(page)));
    }
}
