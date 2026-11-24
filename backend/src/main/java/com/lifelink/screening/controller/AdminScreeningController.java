package com.lifelink.screening.controller;

import com.lifelink.common.response.ApiResponse;
import com.lifelink.screening.dto.RecordScreeningRequest;
import com.lifelink.screening.dto.ScreeningResponse;
import com.lifelink.screening.service.ScreeningService;
import com.lifelink.user.model.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/screenings")
@Tag(name = "Admin — Health Screening", description = "Endpoints for authorized clinical personnel to record donor health vitals and eligibility outcomes")
@PreAuthorize("hasRole('ADMIN')")
public class AdminScreeningController {

    private final ScreeningService screeningService;

    public AdminScreeningController(ScreeningService screeningService) {
        this.screeningService = screeningService;
    }

    @PostMapping
    @Operation(summary = "Record Donor Screening", description = "Records physical vitals (Hemoglobin, BP, pulse, weight, temp) and medical eligibility outcome.")
    public ResponseEntity<ApiResponse<ScreeningResponse>> recordScreening(
            @Valid @RequestBody RecordScreeningRequest request,
            @AuthenticationPrincipal User staff) {

        ScreeningResponse response = screeningService.recordScreening(request, staff);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Donor screening recorded successfully.", response));
    }

    @GetMapping("/appointment/{appointmentId}")
    @Operation(summary = "Get Screening by Appointment", description = "Retrieves the medical screening record linked to a specific appointment.")
    public ResponseEntity<ApiResponse<ScreeningResponse>> getScreeningByAppointment(@PathVariable UUID appointmentId) {
        ScreeningResponse response = screeningService.getScreeningByAppointmentId(appointmentId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Screening by ID", description = "Retrieves screening details by screening UUID.")
    public ResponseEntity<ApiResponse<ScreeningResponse>> getScreeningById(@PathVariable UUID id) {
        ScreeningResponse response = screeningService.getScreeningById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
