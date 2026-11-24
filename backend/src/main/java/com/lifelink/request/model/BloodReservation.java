package com.lifelink.request.model;

import com.lifelink.common.model.BaseEntity;
import com.lifelink.inventory.model.BloodUnit;
import com.lifelink.user.model.User;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "blood_reservation")
public class BloodReservation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_item_id", nullable = false)
    private BloodRequestItem requestItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "blood_unit_id", nullable = false)
    private BloodUnit bloodUnit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reserved_by", nullable = false)
    private User reservedBy;

    @Column(name = "reserved_at", nullable = false)
    private Instant reservedAt = Instant.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReservationStatus status = ReservationStatus.ACTIVE;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "cancellation_reason")
    private String cancellationReason;

    public BloodReservation() {
    }

    public BloodReservation(BloodRequestItem requestItem, BloodUnit bloodUnit, User reservedBy) {
        this.requestItem = requestItem;
        this.bloodUnit = bloodUnit;
        this.reservedBy = reservedBy;
        this.reservedAt = Instant.now();
        this.status = ReservationStatus.ACTIVE;
    }

    public BloodRequestItem getRequestItem() {
        return requestItem;
    }

    public void setRequestItem(BloodRequestItem requestItem) {
        this.requestItem = requestItem;
    }

    public BloodUnit getBloodUnit() {
        return bloodUnit;
    }

    public void setBloodUnit(BloodUnit bloodUnit) {
        this.bloodUnit = bloodUnit;
    }

    public User getReservedBy() {
        return reservedBy;
    }

    public void setReservedBy(User reservedBy) {
        this.reservedBy = reservedBy;
    }

    public Instant getReservedAt() {
        return reservedAt;
    }

    public void setReservedAt(Instant reservedAt) {
        this.reservedAt = reservedAt;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(Instant cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }
}
