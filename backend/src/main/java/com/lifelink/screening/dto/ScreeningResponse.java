package com.lifelink.screening.dto;

import com.lifelink.screening.model.ScreeningOutcome;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class ScreeningResponse {

    private UUID id;
    private UUID appointmentId;
    private UUID donorId;
    private String donorName;
    private UUID screenedById;
    private String screenedByName;
    private Instant screeningDate;
    private BigDecimal hemoglobinLevel;
    private int bloodPressureSystolic;
    private int bloodPressureDiastolic;
    private int pulseRate;
    private BigDecimal weightKg;
    private BigDecimal temperatureCelsius;
    private ScreeningOutcome screeningOutcome;
    private String deferralReason;
    private String notes;

    public ScreeningResponse() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(UUID appointmentId) {
        this.appointmentId = appointmentId;
    }

    public UUID getDonorId() {
        return donorId;
    }

    public void setDonorId(UUID donorId) {
        this.donorId = donorId;
    }

    public String getDonorName() {
        return donorName;
    }

    public void setDonorName(String donorName) {
        this.donorName = donorName;
    }

    public UUID getScreenedById() {
        return screenedById;
    }

    public void setScreenedById(UUID screenedById) {
        this.screenedById = screenedById;
    }

    public String getScreenedByName() {
        return screenedByName;
    }

    public void setScreenedByName(String screenedByName) {
        this.screenedByName = screenedByName;
    }

    public Instant getScreeningDate() {
        return screeningDate;
    }

    public void setScreeningDate(Instant screeningDate) {
        this.screeningDate = screeningDate;
    }

    public BigDecimal getHemoglobinLevel() {
        return hemoglobinLevel;
    }

    public void setHemoglobinLevel(BigDecimal hemoglobinLevel) {
        this.hemoglobinLevel = hemoglobinLevel;
    }

    public int getBloodPressureSystolic() {
        return bloodPressureSystolic;
    }

    public void setBloodPressureSystolic(int bloodPressureSystolic) {
        this.bloodPressureSystolic = bloodPressureSystolic;
    }

    public int getBloodPressureDiastolic() {
        return bloodPressureDiastolic;
    }

    public void setBloodPressureDiastolic(int bloodPressureDiastolic) {
        this.bloodPressureDiastolic = bloodPressureDiastolic;
    }

    public int getPulseRate() {
        return pulseRate;
    }

    public void setPulseRate(int pulseRate) {
        this.pulseRate = pulseRate;
    }

    public BigDecimal getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(BigDecimal weightKg) {
        this.weightKg = weightKg;
    }

    public BigDecimal getTemperatureCelsius() {
        return temperatureCelsius;
    }

    public void setTemperatureCelsius(BigDecimal temperatureCelsius) {
        this.temperatureCelsius = temperatureCelsius;
    }

    public ScreeningOutcome getScreeningOutcome() {
        return screeningOutcome;
    }

    public void setScreeningOutcome(ScreeningOutcome screeningOutcome) {
        this.screeningOutcome = screeningOutcome;
    }

    public String getDeferralReason() {
        return deferralReason;
    }

    public void setDeferralReason(String deferralReason) {
        this.deferralReason = deferralReason;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
