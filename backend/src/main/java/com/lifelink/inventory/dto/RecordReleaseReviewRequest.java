package com.lifelink.inventory.dto;

import com.lifelink.inventory.model.ReleaseDecision;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class RecordReleaseReviewRequest {

    @NotNull(message = "Blood unit ID is required")
    private UUID bloodUnitId;

    @NotNull(message = "Release decision is required (RELEASE, REJECT, HOLD)")
    private ReleaseDecision decision;

    private String reason;

    public RecordReleaseReviewRequest() {
    }

    public UUID getBloodUnitId() {
        return bloodUnitId;
    }

    public void setBloodUnitId(UUID bloodUnitId) {
        this.bloodUnitId = bloodUnitId;
    }

    public ReleaseDecision getDecision() {
        return decision;
    }

    public void setDecision(ReleaseDecision decision) {
        this.decision = decision;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
