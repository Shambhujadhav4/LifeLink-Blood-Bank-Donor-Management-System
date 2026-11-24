package com.lifelink.appointment.controller;

import com.lifelink.appointment.dto.AppointmentResponse;
import com.lifelink.appointment.dto.CreateAppointmentRequest;
import com.lifelink.appointment.service.AppointmentService;
import com.lifelink.common.response.ApiResponse;
import com.lifelink.common.response.PageResponse;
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
@RequestMapping("/api/v1/donors/me/appointments")
@Tag(name = "Donor Appointments", description = "Endpoints for donors to book, inspect, and cancel donation appointments")
@PreAuthorize("hasRole('DONOR')")
public class DonorAppointmentController {

    private final AppointmentService appointmentService;

    public DonorAppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    @Operation(summary = "Book Appointment", description = "Submits a new donation appointment request for an eligible donor.")
    public ResponseEntity<ApiResponse<AppointmentResponse>> requestAppointment(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateAppointmentRequest request) {

        AppointmentResponse response = appointmentService.requestAppointment(user, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Appointment request submitted successfully.", response));
    }

    @GetMapping
    @Operation(summary = "List My Appointments", description = "Retrieves paginated appointment history for the logged-in donor.")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> getMyAppointments(
            @AuthenticationPrincipal User user,
            @PageableDefault(size = 10, sort = "preferredDate", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<AppointmentResponse> page = appointmentService.getDonorAppointments(user, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.of(page)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel Appointment", description = "Cancels an appointment if more than 24 hours prior to scheduled date.")
    public ResponseEntity<ApiResponse<AppointmentResponse>> cancelAppointment(
            @AuthenticationPrincipal User user,
            @PathVariable UUID id) {

        AppointmentResponse cancelled = appointmentService.cancelAppointmentByDonor(user, id);
        return ResponseEntity.ok(ApiResponse.success("Appointment successfully cancelled.", cancelled));
    }
}
