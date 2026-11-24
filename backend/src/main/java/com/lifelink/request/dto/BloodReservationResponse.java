package com.lifelink.request.dto;

import com.lifelink.inventory.dto.BloodUnitResponse;
import com.lifelink.request.model.ReservationStatus;

import java.time.Instant;
import java.util.UUID;

public class BloodReservationResponse {

    private UUID id;
    private UUID requestItemId;
    private UUID bloodUnitId;
    private BloodUnitResponse bloodUnit;
    private UUID reservedById;
    private String reservedByName;
    private Instant reservedAt;
    private ReservationStatus status;
    private Instant cancelledAt;
    private String cancellationReason;

    public BloodReservationResponse() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getRequestItemId() {
        return requestItemId;
    }

    public void setRequestItemId(UUID requestItemId) {
        this.requestItemId = requestItemId;
    }

    public UUID getBloodUnitId() {
        return bloodUnitId;
    }

    public void setBloodUnitId(UUID bloodUnitId) {
        this.bloodUnitId = bloodUnitId;
    }

    public BloodUnitResponse getBloodUnit() {
        return bloodUnit;
    }

    public void setBloodUnit(BloodUnitResponse bloodUnit) {
        this.bloodUnit = bloodUnit;
    }

    public UUID getReservedById() {
        return reservedById;
    }

    public void setReservedById(UUID reservedById) {
        this.reservedById = reservedById;
    }

    public String getReservedByName() {
        return reservedByName;
    }

    public void setReservedByName(String reservedByName) {
        this.reservedByName = reservedByName;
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
