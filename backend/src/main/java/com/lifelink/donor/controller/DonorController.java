package com.lifelink.donor.controller;

import com.lifelink.common.response.ApiResponse;
import com.lifelink.donor.dto.request.UpdateDonorProfileRequest;
import com.lifelink.donor.dto.response.DonorEligibilityResponse;
import com.lifelink.donor.dto.response.DonorProfileResponse;
import com.lifelink.donor.service.DonorService;
import com.lifelink.user.model.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/donors")
@Tag(name = "Donor Operations", description = "Endpoints for blood donors to manage their personal profile and check donation eligibility")
@PreAuthorize("hasRole('DONOR')")
public class DonorController {

    private final DonorService donorService;

    public DonorController(DonorService donorService) {
        this.donorService = donorService;
    }

    @GetMapping("/me")
    @Operation(summary = "Get Donor Profile", description = "Retrieves the full demographic and donation history profile of the logged-in donor.")
    public ResponseEntity<ApiResponse<DonorProfileResponse>> getProfile(@AuthenticationPrincipal User user) {
        DonorProfileResponse profile = donorService.getDonorProfile(user);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @PutMapping("/me")
    @Operation(summary = "Update Donor Profile", description = "Updates address, phone number, and blood type for the logged-in donor.")
    public ResponseEntity<ApiResponse<DonorProfileResponse>> updateProfile(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdateDonorProfileRequest request) {
        DonorProfileResponse profile = donorService.updateDonorProfile(user, request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully.", profile));
    }

    @GetMapping("/me/eligibility")
    @Operation(summary = "Check Donation Eligibility", description = "Calculates donor eligibility based on age, deferral flags, and the 56-day rest window.")
    public ResponseEntity<ApiResponse<DonorEligibilityResponse>> checkEligibility(@AuthenticationPrincipal User user) {
        DonorEligibilityResponse eligibility = donorService.checkEligibility(user);
        return ResponseEntity.ok(ApiResponse.success(eligibility));
    }
}
