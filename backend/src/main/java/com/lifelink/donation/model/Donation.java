package com.lifelink.donation.model;

import com.lifelink.common.model.BaseEntity;
import com.lifelink.donor.model.DonorProfile;
import com.lifelink.screening.model.DonationScreening;
import com.lifelink.user.model.User;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "donation")
public class Donation extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "screening_id", nullable = false, unique = true)
    private DonationScreening screening;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "donor_id", nullable = false)
    private DonorProfile donor;

    @Column(name = "donation_date", nullable = false)
    private Instant donationDate = Instant.now();

    @Column(name = "volume_ml", nullable = false)
    private int volumeMl = 450;

    @Enumerated(EnumType.STRING)
    @Column(name = "donation_type", nullable = false, length = 30)
    private DonationType donationType = DonationType.WHOLE_BLOOD;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by", nullable = false)
    private User recordedBy;

    @Column(name = "notes")
    private String notes;

    public Donation() {
    }

    public DonationScreening getScreening() {
        return screening;
    }

    public void setScreening(DonationScreening screening) {
        this.screening = screening;
    }

    public DonorProfile getDonor() {
        return donor;
    }

    public void setDonor(DonorProfile donor) {
        this.donor = donor;
    }

    public Instant getDonationDate() {
        return donationDate;
    }

    public void setDonationDate(Instant donationDate) {
        this.donationDate = donationDate;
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

    public User getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(User recordedBy) {
        this.recordedBy = recordedBy;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
