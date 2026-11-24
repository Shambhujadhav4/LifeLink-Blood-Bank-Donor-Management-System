package com.lifelink.request.dto;

import jakarta.validation.constraints.NotBlank;

public class CancelReservationRequest {

    @NotBlank(message = "Cancellation justification is required")
    private String reason;

    public CancelReservationRequest() {
    }

    public CancelReservationRequest(String reason) {
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
