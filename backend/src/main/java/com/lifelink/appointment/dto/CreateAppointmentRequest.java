package com.lifelink.appointment.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class CreateAppointmentRequest {

    @NotNull(message = "Preferred date is required")
    @Future(message = "Appointment date must be in the future")
    private LocalDate preferredDate;

    @NotBlank(message = "Preferred time slot is required (e.g. '09:00-10:00')")
    private String preferredTimeSlot;

    public CreateAppointmentRequest() {
    }

    public LocalDate getPreferredDate() {
        return preferredDate;
    }

    public void setPreferredDate(LocalDate preferredDate) {
        this.preferredDate = preferredDate;
    }

    public String getPreferredTimeSlot() {
        return preferredTimeSlot;
    }

    public void setPreferredTimeSlot(String preferredTimeSlot) {
        this.preferredTimeSlot = preferredTimeSlot;
    }
}
