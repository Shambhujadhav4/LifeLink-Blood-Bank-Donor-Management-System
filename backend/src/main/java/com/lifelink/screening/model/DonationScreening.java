package com.lifelink.screening.model;

import com.lifelink.appointment.model.Appointment;
import com.lifelink.common.model.BaseEntity;
import com.lifelink.donor.model.DonorProfile;
import com.lifelink.user.model.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "donation_screening")
public class DonationScreening extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id", nullable = false, unique = true)
    private Appointment appointment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "donor_id", nullable = false)
    private DonorProfile donor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "screened_by", nullable = false)
    private User screenedBy;

    @Column(name = "screening_date", nullable = false)
    private Instant screeningDate = Instant.now();

    @Column(name = "hemoglobin_level", nullable = false, precision = 4, scale = 1)
    private BigDecimal hemoglobinLevel;

    @Column(name = "blood_pressure_systolic", nullable = false)
    private int bloodPressureSystolic;

    @Column(name = "blood_pressure_diastolic", nullable = false)
    private int bloodPressureDiastolic;

    @Column(name = "pulse_rate", nullable = false)
    private int pulseRate;

    @Column(name = "weight_kg", nullable = false, precision = 5, scale = 1)
    private BigDecimal weightKg;

    @Column(name = "temperature_celsius", nullable = false, precision = 4, scale = 1)
    private BigDecimal temperatureCelsius;

    @Enumerated(EnumType.STRING)
    @Column(name = "screening_outcome", nullable = false, length = 20)
    private ScreeningOutcome screeningOutcome;

    @Column(name = "deferral_reason")
    private String deferralReason;

    @Column(name = "notes")
    private String notes;

    public DonationScreening() {
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public void setAppointment(Appointment appointment) {
        this.appointment = appointment;
    }

    public DonorProfile getDonor() {
        return donor;
    }

    public void setDonor(DonorProfile donor) {
        this.donor = donor;
    }

    public User getScreenedBy() {
        return screenedBy;
    }

    public void setScreenedBy(User screenedBy) {
        this.screenedBy = screenedBy;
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
