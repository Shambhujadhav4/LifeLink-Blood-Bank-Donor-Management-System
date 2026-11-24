package com.lifelink.request.controller;

import com.lifelink.common.response.ApiResponse;
import com.lifelink.common.response.PageResponse;
import com.lifelink.request.dto.*;
import com.lifelink.request.model.BloodRequestStatus;
import com.lifelink.request.model.RequestUrgency;
import com.lifelink.request.service.BloodRequestService;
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

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/requests")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Blood Requests & Dispatch", description = "Endpoints for managing hospital requisitions, inventory reservation, and clinical issuance")
public class AdminBloodRequestController {

    private final BloodRequestService bloodRequestService;

    public AdminBloodRequestController(BloodRequestService bloodRequestService) {
        this.bloodRequestService = bloodRequestService;
    }

    @GetMapping
    @Operation(summary = "Search hospital requests with status and urgency filters")
    public ResponseEntity<PageResponse<BloodRequestResponse>> searchRequests(
            @RequestParam(required = false) UUID hospitalId,
            @RequestParam(required = false) BloodRequestStatus status,
            @RequestParam(required = false) RequestUrgency urgency,
            @PageableDefault(sort = "requestDate", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(PageResponse.of(bloodRequestService.searchRequests(hospitalId, status, urgency, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get complete requisition details by ID")
    public ResponseEntity<ApiResponse<BloodRequestResponse>> getRequestById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(bloodRequestService.getRequestById(id)));
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve a hospital requisition")
    public ResponseEntity<ApiResponse<BloodRequestResponse>> approveRequest(
            @PathVariable UUID id,
            @RequestParam(required = false) String adminNotes,
            @AuthenticationPrincipal User admin) {

        BloodRequestResponse response = bloodRequestService.approveRequest(id, adminNotes, admin);
        return ResponseEntity.ok(ApiResponse.success("Blood request approved successfully", response));
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "Reject a hospital requisition with justification reason")
    public ResponseEntity<ApiResponse<BloodRequestResponse>> rejectRequest(
            @PathVariable UUID id,
            @Valid @RequestBody RejectBloodRequest rejectDto,
            @AuthenticationPrincipal User admin) {

        BloodRequestResponse response = bloodRequestService.rejectRequest(id, rejectDto, admin);
        return ResponseEntity.ok(ApiResponse.success("Blood request rejected", response));
    }

    @PostMapping("/items/{itemId}/reserve")
    @Operation(summary = "Atomically reserve available matching blood units for a requisition item (FEFO)")
    public ResponseEntity<ApiResponse<BloodRequestItemResponse>> reserveUnitsForItem(
            @PathVariable UUID itemId,
            @RequestBody(required = false) ReserveUnitsRequest reserveDto,
            @AuthenticationPrincipal User admin) {

        BloodRequestItemResponse response = bloodRequestService.reserveUnitsForItem(itemId, reserveDto, admin);
        return ResponseEntity.ok(ApiResponse.success("Blood units reserved successfully", response));
    }

    @PostMapping("/reservations/{reservationId}/issue")
    @Operation(summary = "Issue a reserved blood unit for patient transfusion")
    public ResponseEntity<ApiResponse<BloodIssueResponse>> issueReservedUnit(
            @PathVariable UUID reservationId,
            @Valid @RequestBody IssueBloodUnitRequest issueDto,
            @AuthenticationPrincipal User admin) {

        BloodIssueResponse response = bloodRequestService.issueReservedUnit(reservationId, issueDto, admin);
        return ResponseEntity.ok(ApiResponse.success("Blood unit issued successfully", response));
    }

    @PostMapping("/reservations/{reservationId}/cancel")
    @Operation(summary = "Cancel an active blood reservation and release unit back to available inventory")
    public ResponseEntity<ApiResponse<BloodReservationResponse>> cancelReservation(
            @PathVariable UUID reservationId,
            @Valid @RequestBody CancelReservationRequest cancelDto,
            @AuthenticationPrincipal User admin) {

        BloodReservationResponse response = bloodRequestService.cancelReservation(reservationId, cancelDto, admin);
        return ResponseEntity.ok(ApiResponse.success("Blood unit reservation cancelled and returned to inventory", response));
    }
}
