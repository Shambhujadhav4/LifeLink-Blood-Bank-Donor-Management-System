package com.lifelink.donation.controller;

import com.lifelink.common.response.ApiResponse;
import com.lifelink.common.response.PageResponse;
import com.lifelink.donation.dto.DonationResponse;
import com.lifelink.donation.dto.RecordDonationRequest;
import com.lifelink.donation.service.DonationService;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/donations")
@Tag(name = "Admin — Donations", description = "Endpoints for authorized clinical personnel to record and review phlebotomy donation collections")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDonationController {

    private final DonationService donationService;

    public AdminDonationController(DonationService donationService) {
        this.donationService = donationService;
    }

    @PostMapping
    @Operation(summary = "Record Blood Donation", description = "Logs a phlebotomy collection event for a passed medical screening.")
    public ResponseEntity<ApiResponse<DonationResponse>> recordDonation(
            @Valid @RequestBody RecordDonationRequest request,
            @AuthenticationPrincipal User staff) {

        DonationResponse response = donationService.recordDonation(request, staff);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Blood donation recorded successfully.", response));
    }

    @GetMapping
    @Operation(summary = "List All Donations", description = "Paginated list of all blood collection events across the system.")
    public ResponseEntity<ApiResponse<PageResponse<DonationResponse>>> getDonations(
            @PageableDefault(size = 20, sort = "donationDate", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<DonationResponse> page = donationService.getAllDonations(pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.of(page)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Donation by ID", description = "Retrieves donation collection record details by UUID.")
    public ResponseEntity<ApiResponse<DonationResponse>> getDonationById(@PathVariable UUID id) {
        DonationResponse response = donationService.getDonationById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
