package com.lifelink.donor.controller;

import com.lifelink.common.response.ApiResponse;
import com.lifelink.common.response.PageResponse;
import com.lifelink.donor.dto.request.UpdateEligibilityRequest;
import com.lifelink.donor.dto.response.DonorProfileResponse;
import com.lifelink.donor.service.DonorService;
import com.lifelink.user.model.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/donors")
@Tag(name = "Admin — Donor Management", description = "Administrator endpoints for searching, reviewing, and updating donor accounts")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDonorController {

    private final DonorService donorService;

    public AdminDonorController(DonorService donorService) {
        this.donorService = donorService;
    }

    @GetMapping
    @Operation(summary = "Search Donors", description = "Paginated search across donors by name, city, phone, blood group, or eligibility status.")
    public ResponseEntity<ApiResponse<PageResponse<DonorProfileResponse>>> getDonors(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String bloodGroup,
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<DonorProfileResponse> page = donorService.getDonors(search, bloodGroup, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.of(page)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Donor by ID", description = "Retrieves full donor profile and history by donor ID.")
    public ResponseEntity<ApiResponse<DonorProfileResponse>> getDonorById(@PathVariable UUID id) {
        DonorProfileResponse profile = donorService.getDonorById(id);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @PatchMapping("/{id}/eligibility")
    @Operation(summary = "Update Donor Eligibility", description = "Manually updates a donor's eligibility status with required justification.")
    public ResponseEntity<ApiResponse<DonorProfileResponse>> updateEligibility(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateEligibilityRequest request,
            @AuthenticationPrincipal User admin) {

        DonorProfileResponse updated = donorService.updateDonorEligibility(id, request, admin);
        return ResponseEntity.ok(ApiResponse.success("Donor eligibility updated successfully.", updated));
    }
}
