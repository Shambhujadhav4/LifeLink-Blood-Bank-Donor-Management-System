package com.lifelink.hospital.controller;

import com.lifelink.common.response.ApiResponse;
import com.lifelink.hospital.dto.request.UpdateHospitalProfileRequest;
import com.lifelink.hospital.dto.response.HospitalProfileResponse;
import com.lifelink.hospital.service.HospitalService;
import com.lifelink.user.model.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/hospitals")
@Tag(name = "Hospital Operations", description = "Endpoints for medical facilities to manage their profile and track verification status")
@PreAuthorize("hasRole('HOSPITAL')")
public class HospitalController {

    private final HospitalService hospitalService;

    public HospitalController(HospitalService hospitalService) {
        this.hospitalService = hospitalService;
    }

    @GetMapping("/me")
    @Operation(summary = "Get Hospital Profile", description = "Retrieves the authenticated hospital's organization details and licensing verification status.")
    public ResponseEntity<ApiResponse<HospitalProfileResponse>> getProfile(@AuthenticationPrincipal User user) {
        HospitalProfileResponse profile = hospitalService.getHospitalProfile(user);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @PutMapping("/me")
    @Operation(summary = "Update Hospital Profile", description = "Updates address, contact phone, and administrative communication email.")
    public ResponseEntity<ApiResponse<HospitalProfileResponse>> updateProfile(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdateHospitalProfileRequest request) {
        HospitalProfileResponse profile = hospitalService.updateHospitalProfile(user, request);
        return ResponseEntity.ok(ApiResponse.success("Hospital profile updated successfully.", profile));
    }
}
