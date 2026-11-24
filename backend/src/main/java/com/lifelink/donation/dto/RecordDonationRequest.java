package com.lifelink.donation.dto;

import com.lifelink.donation.model.DonationType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class RecordDonationRequest {

    @NotNull(message = "Screening ID is required")
    private UUID screeningId;

    @Min(value = 200, message = "Donation volume must be at least 200 mL")
    @Max(value = 600, message = "Donation volume cannot exceed 600 mL")
    private int volumeMl = 450;

    @NotNull(message = "Donation type is required")
    private DonationType donationType = DonationType.WHOLE_BLOOD;

    private String notes;

    public RecordDonationRequest() {
    }

    public UUID getScreeningId() {
        return screeningId;
    }

    public void setScreeningId(UUID screeningId) {
        this.screeningId = screeningId;
    }

    public int getVolumeMl() {
        return volumeMl;
    }

    public void setVolumeMl(int volumeMl) {
        this.volumeMl = volumeMl;
    }

    public DonationType getDonationType() {
        return donationType;
    }

    public void setDonationType(DonationType donationType) {
        this.donationType = donationType;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
