package com.lifelink.appointment.controller;

import com.lifelink.appointment.dto.AppointmentResponse;
import com.lifelink.appointment.dto.ConfirmAppointmentRequest;
import com.lifelink.appointment.model.AppointmentStatus;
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
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/appointments")
@Tag(name = "Admin — Appointments", description = "Administrator endpoints for reviewing, confirming, and managing donor appointments")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAppointmentController {

    private final AppointmentService appointmentService;

    public AdminAppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping
    @Operation(summary = "Search Appointments", description = "Paginated calendar search of appointments by status and date.")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> getAppointments(
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @PageableDefault(size = 20, sort = "preferredDate", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<AppointmentResponse> page = appointmentService.getAppointments(status, date, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.of(page)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Appointment by ID", description = "Retrieves appointment details by UUID.")
    public ResponseEntity<ApiResponse<AppointmentResponse>> getAppointmentById(@PathVariable UUID id) {
        AppointmentResponse appointment = appointmentService.getAppointmentById(id);
        return ResponseEntity.ok(ApiResponse.success(appointment));
    }

    @PatchMapping("/{id}/confirm")
    @Operation(summary = "Confirm Appointment", description = "Confirms a requested appointment and assigns confirmed schedule.")
    public ResponseEntity<ApiResponse<AppointmentResponse>> confirmAppointment(
            @PathVariable UUID id,
            @Valid @RequestBody ConfirmAppointmentRequest request,
            @AuthenticationPrincipal User admin) {

        AppointmentResponse confirmed = appointmentService.confirmAppointment(id, request, admin);
        return ResponseEntity.ok(ApiResponse.success("Appointment successfully confirmed.", confirmed));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel Appointment (Admin)", description = "Administratively cancels an appointment with documented notes.")
    public ResponseEntity<ApiResponse<AppointmentResponse>> cancelAppointment(
            @PathVariable UUID id,
            @RequestParam(required = false) String reason,
            @AuthenticationPrincipal User admin) {

        AppointmentResponse cancelled = appointmentService.cancelAppointmentByAdmin(id, reason, admin);
        return ResponseEntity.ok(ApiResponse.success("Appointment cancelled.", cancelled));
    }
}
