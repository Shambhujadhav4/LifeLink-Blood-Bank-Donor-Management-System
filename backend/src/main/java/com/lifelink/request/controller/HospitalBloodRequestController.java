package com.lifelink.request.controller;

import com.lifelink.common.response.ApiResponse;
import com.lifelink.common.response.PageResponse;
import com.lifelink.request.dto.BloodRequestResponse;
import com.lifelink.request.dto.CreateBloodRequest;
import com.lifelink.request.model.BloodRequestStatus;
import com.lifelink.request.service.BloodRequestService;
import com.lifelink.user.model.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
@RequestMapping("/api/v1/hospitals/requests")
@PreAuthorize("hasAnyRole('HOSPITAL', 'ADMIN')")
@Tag(name = "Hospital Blood Requests", description = "Endpoints for verified hospital facilities to submit and monitor blood requisitions")
public class HospitalBloodRequestController {

    private final BloodRequestService bloodRequestService;

    public HospitalBloodRequestController(BloodRequestService bloodRequestService) {
        this.bloodRequestService = bloodRequestService;
    }

    @PostMapping
    @Operation(summary = "Submit a new blood requisition for clinical supply")
    public ResponseEntity<ApiResponse<BloodRequestResponse>> createRequest(
            @Valid @RequestBody CreateBloodRequest request,
            @AuthenticationPrincipal User hospitalUser) {

        BloodRequestResponse response = bloodRequestService.createRequest(request, hospitalUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Blood requisition submitted successfully", response));
    }

    @GetMapping
    @Operation(summary = "List requisitions submitted by the authenticated hospital")
    public ResponseEntity<PageResponse<BloodRequestResponse>> getMyRequests(
            @RequestParam(required = false) BloodRequestStatus status,
            @PageableDefault(sort = "requestDate", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal User hospitalUser) {

        return ResponseEntity.ok(PageResponse.of(bloodRequestService.getHospitalRequests(hospitalUser, status, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get detailed status and line items for a requisition")
    public ResponseEntity<ApiResponse<BloodRequestResponse>> getRequestById(
            @PathVariable UUID id,
            @AuthenticationPrincipal User hospitalUser) {

        return ResponseEntity.ok(ApiResponse.success(bloodRequestService.getHospitalRequestById(id, hospitalUser)));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel a pending blood requisition")
    public ResponseEntity<ApiResponse<BloodRequestResponse>> cancelRequest(
            @PathVariable UUID id,
            @AuthenticationPrincipal User hospitalUser) {

        BloodRequestResponse response = bloodRequestService.cancelRequest(id, hospitalUser);
        return ResponseEntity.ok(ApiResponse.success("Blood requisition cancelled successfully", response));
    }
}
