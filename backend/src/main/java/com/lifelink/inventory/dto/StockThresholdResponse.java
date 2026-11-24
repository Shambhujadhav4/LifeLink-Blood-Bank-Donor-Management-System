package com.lifelink.inventory.dto;

import com.lifelink.inventory.model.ComponentType;

import java.util.UUID;

public class StockThresholdResponse {

    private UUID id;
    private String bloodGroup;
    private String rhFactor;
    private ComponentType componentType;
    private int minimumUnits;

    public StockThresholdResponse() {
    }

    public StockThresholdResponse(UUID id, String bloodGroup, String rhFactor, ComponentType componentType, int minimumUnits) {
        this.id = id;
        this.bloodGroup = bloodGroup;
        this.rhFactor = rhFactor;
        this.componentType = componentType;
        this.minimumUnits = minimumUnits;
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

    public int getMinimumUnits() {
        return minimumUnits;
    }

    public void setMinimumUnits(int minimumUnits) {
        this.minimumUnits = minimumUnits;
    }
}
