package com.lifelink.inventory.controller;

import com.lifelink.common.response.ApiResponse;
import com.lifelink.common.response.PageResponse;
import com.lifelink.inventory.dto.*;
import com.lifelink.inventory.model.BloodUnitStatus;
import com.lifelink.inventory.model.ComponentType;
import com.lifelink.inventory.service.BloodInventoryService;
import com.lifelink.user.model.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/inventory")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Blood Inventory", description = "Endpoints for managing blood units, release reviews, discards, and thresholds")
public class AdminInventoryController {

    private final BloodInventoryService bloodInventoryService;

    public AdminInventoryController(BloodInventoryService bloodInventoryService) {
        this.bloodInventoryService = bloodInventoryService;
    }

    @GetMapping("/units")
    @Operation(summary = "Search blood units with multi-criteria filters")
    public ResponseEntity<PageResponse<BloodUnitResponse>> searchUnits(
            @RequestParam(required = false) BloodUnitStatus status,
            @RequestParam(required = false) String bloodGroup,
            @RequestParam(required = false) String rhFactor,
            @RequestParam(required = false) ComponentType componentType,
            @PageableDefault(sort = "collectionDate", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(PageResponse.of(bloodInventoryService.searchUnits(status, bloodGroup, rhFactor, componentType, pageable)));
    }

    @GetMapping("/units/{id}")
    @Operation(summary = "Get detailed blood unit information by ID")
    public ResponseEntity<ApiResponse<BloodUnitResponse>> getUnitById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(bloodInventoryService.getUnitById(id)));
    }

    @PostMapping("/release-reviews")
    @Operation(summary = "Conduct clinical release review (Release to Available, Reject/Discard, or Hold)")
    public ResponseEntity<ApiResponse<BloodUnitResponse>> recordReleaseReview(
            @Valid @RequestBody RecordReleaseReviewRequest request,
            @AuthenticationPrincipal User staff) {

        BloodUnitResponse response = bloodInventoryService.recordReleaseReview(request, staff);
        return ResponseEntity.ok(ApiResponse.success("Blood unit release review recorded successfully", response));
    }

    @PatchMapping("/units/{id}/discard")
    @Operation(summary = "Manually discard a blood unit with audit justification")
    public ResponseEntity<ApiResponse<BloodUnitResponse>> discardUnit(
            @PathVariable UUID id,
            @Valid @RequestBody DiscardUnitRequest request,
            @AuthenticationPrincipal User staff) {

        BloodUnitResponse response = bloodInventoryService.discardUnit(id, request, staff);
        return ResponseEntity.ok(ApiResponse.success("Blood unit discarded successfully", response));
    }

    @GetMapping("/summary")
    @Operation(summary = "Get aggregated stock breakdown across all blood groups and components")
    public ResponseEntity<ApiResponse<List<InventorySummaryResponse>>> getInventorySummary() {
        return ResponseEntity.ok(ApiResponse.success(bloodInventoryService.getInventorySummary()));
    }

    @GetMapping("/thresholds")
    @Operation(summary = "List all minimum stock threshold alert levels")
    public ResponseEntity<ApiResponse<List<StockThresholdResponse>>> getStockThresholds() {
        return ResponseEntity.ok(ApiResponse.success(bloodInventoryService.getStockThresholds()));
    }

    @PutMapping("/thresholds")
    @Operation(summary = "Create or update a minimum stock alert threshold")
    public ResponseEntity<ApiResponse<StockThresholdResponse>> updateStockThreshold(
            @Valid @RequestBody StockThresholdRequest request) {

        StockThresholdResponse response = bloodInventoryService.updateStockThreshold(request);
        return ResponseEntity.ok(ApiResponse.success("Stock threshold updated successfully", response));
    }
}
