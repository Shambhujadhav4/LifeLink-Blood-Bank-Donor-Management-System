package com.lifelink.request.dto;

import com.lifelink.inventory.model.ComponentType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BloodRequestItemResponse {

    private UUID id;
    private String bloodGroup;
    private String rhFactor;
    private ComponentType componentType;
    private int quantityRequested;
    private Integer quantityApproved;
    private int quantityFulfilled;
    private String notes;
    private List<BloodReservationResponse> reservations = new ArrayList<>();

    public BloodRequestItemResponse() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public ComponentType getComponentType() {
        return componentType;
    }

    public void setComponentType(ComponentType componentType) {
        this.componentType = componentType;
    }

    public int getQuantityRequested() {
        return quantityRequested;
    }

    public void setQuantityRequested(int quantityRequested) {
        this.quantityRequested = quantityRequested;
    }

    public Integer getQuantityApproved() {
        return quantityApproved;
    }

    public void setQuantityApproved(Integer quantityApproved) {
        this.quantityApproved = quantityApproved;
    }

    public int getQuantityFulfilled() {
        return quantityFulfilled;
    }

    public void setQuantityFulfilled(int quantityFulfilled) {
        this.quantityFulfilled = quantityFulfilled;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public List<BloodReservationResponse> getReservations() {
        return reservations;
    }

    public void setReservations(List<BloodReservationResponse> reservations) {
        this.reservations = reservations;
    }
}
