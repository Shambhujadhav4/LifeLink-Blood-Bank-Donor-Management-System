package com.lifelink.donor.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public class UpdateEligibilityRequest {

    @NotBlank(message = "Eligibility status is required")
    @Pattern(regexp = "^(ELIGIBLE|TEMPORARILY_DEFERRED|PERMANENTLY_DEFERRED)$", message = "Status must be ELIGIBLE, TEMPORARILY_DEFERRED, or PERMANENTLY_DEFERRED")
    private String status;

    private LocalDate deferralEndDate;

    @NotBlank(message = "Clinical reason for status update is mandatory")
    private String reason;

    public UpdateEligibilityRequest() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getDeferralEndDate() {
        return deferralEndDate;
    }

    public void setDeferralEndDate(LocalDate deferralEndDate) {
        this.deferralEndDate = deferralEndDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
