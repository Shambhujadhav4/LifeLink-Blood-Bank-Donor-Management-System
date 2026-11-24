package com.lifelink.inventory.model;

import com.lifelink.common.model.BaseEntity;
import com.lifelink.donation.model.Donation;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "blood_unit")
public class BloodUnit extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "donation_id", nullable = false)
    private Donation donation;

    @Enumerated(EnumType.STRING)
    @Column(name = "component_type", nullable = false, length = 30)
    private ComponentType componentType;

    @Column(name = "blood_group", nullable = false, length = 5)
    private String bloodGroup;

    @Column(name = "rh_factor", nullable = false, length = 10)
    private String rhFactor;

    @Column(name = "volume_ml", nullable = false)
    private int volumeMl;

    @Column(name = "collection_date", nullable = false)
    private LocalDate collectionDate;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "storage_location", nullable = false, length = 100)
    private String storageLocation;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BloodUnitStatus status = BloodUnitStatus.QUARANTINED;

    public BloodUnit() {
    }

    public BloodUnit(Donation donation, ComponentType componentType, String bloodGroup, String rhFactor, int volumeMl, LocalDate collectionDate, String storageLocation) {
        this.donation = donation;
        this.componentType = componentType;
        this.bloodGroup = bloodGroup;
        this.rhFactor = rhFactor;
        this.volumeMl = volumeMl;
        this.collectionDate = collectionDate;
        this.expiryDate = collectionDate.plusDays(componentType.getShelfLifeDays());
        this.storageLocation = storageLocation;
        this.status = BloodUnitStatus.QUARANTINED;
    }

    public Donation getDonation() {
        return donation;
    }

    public void setDonation(Donation donation) {
        this.donation = donation;
    }

    public ComponentType getComponentType() {
        return componentType;
    }

    public void setComponentType(ComponentType componentType) {
        this.componentType = componentType;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getRhFactor() {
        return rhFactor;
    }

    public void setRhFactor(String rhFactor) {
        this.rhFactor = rhFactor;
    }

    public int getVolumeMl() {
        return volumeMl;
    }

    public void setVolumeMl(int volumeMl) {
        this.volumeMl = volumeMl;
    }

    public LocalDate getCollectionDate() {
        return collectionDate;
    }

    public void setCollectionDate(LocalDate collectionDate) {
        this.collectionDate = collectionDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getStorageLocation() {
        return storageLocation;
    }

    public void setStorageLocation(String storageLocation) {
        this.storageLocation = storageLocation;
    }

    public BloodUnitStatus getStatus() {
        return status;
    }

    public void setStatus(BloodUnitStatus status) {
        this.status = status;
    }

    public boolean isExpired() {
        return LocalDate.now().isAfter(this.expiryDate);
    }
}
