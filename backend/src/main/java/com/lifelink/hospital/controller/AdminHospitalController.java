package com.lifelink.hospital.controller;

import com.lifelink.common.response.ApiResponse;
import com.lifelink.common.response.PageResponse;
import com.lifelink.hospital.dto.request.RejectHospitalRequest;
import com.lifelink.hospital.dto.response.HospitalProfileResponse;
import com.lifelink.hospital.service.HospitalService;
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
@RequestMapping("/api/v1/admin/hospitals")
@Tag(name = "Admin — Hospital Oversight", description = "Administrator endpoints for reviewing, verifying, or rejecting hospital facility registrations")
@PreAuthorize("hasRole('ADMIN')")
public class AdminHospitalController {

    private final HospitalService hospitalService;

    public AdminHospitalController(HospitalService hospitalService) {
        this.hospitalService = hospitalService;
    }

    @GetMapping
    @Operation(summary = "Search Hospitals", description = "Paginated list of hospitals, filterable by verification status (PENDING, VERIFIED, REJECTED) or keyword.")
    public ResponseEntity<ApiResponse<PageResponse<HospitalProfileResponse>>> getHospitals(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<HospitalProfileResponse> page = hospitalService.getHospitals(status, search, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.of(page)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Hospital by ID", description = "Retrieves full hospital facility profile and license dossier by ID.")
    public ResponseEntity<ApiResponse<HospitalProfileResponse>> getHospitalById(@PathVariable UUID id) {
        HospitalProfileResponse profile = hospitalService.getHospitalById(id);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @PostMapping("/{id}/verify")
    @Operation(summary = "Verify Hospital License", description = "Approves a pending hospital account, enabling them to submit operational blood requests.")
    public ResponseEntity<ApiResponse<HospitalProfileResponse>> verifyHospital(
            @PathVariable UUID id,
            @AuthenticationPrincipal User admin) {

        HospitalProfileResponse verified = hospitalService.verifyHospital(id, admin);
        return ResponseEntity.ok(ApiResponse.success("Hospital successfully verified and authorized.", verified));
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "Reject Hospital Account", description = "Rejects hospital registration with mandatory justification.")
    public ResponseEntity<ApiResponse<HospitalProfileResponse>> rejectHospital(
            @PathVariable UUID id,
            @Valid @RequestBody RejectHospitalRequest request,
            @AuthenticationPrincipal User admin) {

        HospitalProfileResponse rejected = hospitalService.rejectHospital(id, request, admin);
        return ResponseEntity.ok(ApiResponse.success("Hospital registration rejected.", rejected));
    }
}
