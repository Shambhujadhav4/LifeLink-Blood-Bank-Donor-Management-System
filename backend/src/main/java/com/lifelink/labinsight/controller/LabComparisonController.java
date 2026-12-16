package com.lifelink.labinsight.controller;

import com.lifelink.common.response.ApiResponse;
import com.lifelink.common.response.PageResponse;
import com.lifelink.labinsight.dto.CompareReportsRequest;
import com.lifelink.labinsight.dto.LabComparisonResponseDto;
import com.lifelink.labinsight.dto.LabComparisonSummaryDto;
import com.lifelink.labinsight.service.LabComparisonService;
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
@RequestMapping("/api/v1/lab-reports/comparisons")
@Tag(name = "LabInsight AI — Cross-Laboratory Comparisons", description = "Endpoints for longitudinal comparison, delta percentage analysis, and methodological variation detection across diagnostic laboratories.")
public class LabComparisonController {

    private final LabComparisonService labComparisonService;

    public LabComparisonController(LabComparisonService labComparisonService) {
        this.labComparisonService = labComparisonService;
    }

    @PostMapping
    @Operation(summary = "Compare Two Laboratory Reports", description = "Executes cross-laboratory delta calculation, unit normalization, reference range comparison, and significant divergence detection.")
    public ResponseEntity<ApiResponse<LabComparisonResponseDto>> compareReports(
            @Valid @RequestBody CompareReportsRequest request,
            @AuthenticationPrincipal User currentUser) {

        LabComparisonResponseDto response = labComparisonService.compareReports(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Cross-laboratory report comparison completed successfully.", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Comparison Details", description = "Retrieves stored longitudinal comparison results including per-analyte deltas and methodological discrepancy warnings.")
    public ResponseEntity<ApiResponse<LabComparisonResponseDto>> getComparisonById(
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {

        LabComparisonResponseDto response = labComparisonService.getComparisonById(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    @Operation(summary = "List Laboratory Comparisons", description = "Retrieves paginated history of cross-laboratory comparisons for a patient.")
    public ResponseEntity<ApiResponse<PageResponse<LabComparisonSummaryDto>>> listComparisons(
            @RequestParam(value = "patientId", required = false) UUID patientId,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal User currentUser) {

        Page<LabComparisonSummaryDto> page = labComparisonService.listComparisons(patientId, pageable, currentUser);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.of(page)));
    }
}
