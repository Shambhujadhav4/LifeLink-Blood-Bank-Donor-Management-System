package com.lifelink.appointment.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class ConfirmAppointmentRequest {

    @NotNull(message = "Confirmed scheduled date is required")
    private LocalDate scheduledDate;

    private String adminNotes;

    public ConfirmAppointmentRequest() {
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(LocalDate scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public String getAdminNotes() {
        return adminNotes;
    }

    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }
}
