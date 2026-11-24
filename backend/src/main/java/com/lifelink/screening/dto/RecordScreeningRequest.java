package com.lifelink.screening.dto;

import com.lifelink.screening.model.ScreeningOutcome;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public class RecordScreeningRequest {

    @NotNull(message = "Appointment ID is required")
    private UUID appointmentId;

    @NotNull(message = "Hemoglobin level is required")
    @DecimalMin(value = "5.0", message = "Hemoglobin must be at least 5.0 g/dL")
    @DecimalMax(value = "25.0", message = "Hemoglobin cannot exceed 25.0 g/dL")
    private BigDecimal hemoglobinLevel;

    @Min(value = 70, message = "Systolic blood pressure must be >= 70")
    @Max(value = 220, message = "Systolic blood pressure must be <= 220")
    private int bloodPressureSystolic;

    @Min(value = 40, message = "Diastolic blood pressure must be >= 40")
    @Max(value = 140, message = "Diastolic blood pressure must be <= 140")
    private int bloodPressureDiastolic;

    @Min(value = 40, message = "Pulse rate must be >= 40 bpm")
    @Max(value = 180, message = "Pulse rate must be <= 180 bpm")
    private int pulseRate;

    @NotNull(message = "Body weight in kg is required")
    @DecimalMin(value = "40.0", message = "Minimum weight for donation is 40.0 kg")
    private BigDecimal weightKg;

    @NotNull(message = "Temperature in Celsius is required")
    @DecimalMin(value = "34.0", message = "Temperature must be at least 34.0 °C")
    @DecimalMax(value = "42.0", message = "Temperature cannot exceed 42.0 °C")
    private BigDecimal temperatureCelsius;

    @NotNull(message = "Screening outcome is required (PASS, FAIL, DEFERRED)")
    private ScreeningOutcome screeningOutcome;

    private String deferralReason;
    private String notes;

    public RecordScreeningRequest() {
    }

    public UUID getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(UUID appointmentId) {
        this.appointmentId = appointmentId;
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
