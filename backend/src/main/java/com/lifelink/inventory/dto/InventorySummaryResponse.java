package com.lifelink.inventory.dto;

import com.lifelink.inventory.model.ComponentType;

public class InventorySummaryResponse {

    private String bloodGroup;
    private String rhFactor;
    private ComponentType componentType;
    private long availableUnits;
    private long quarantinedUnits;
    private long reservedUnits;
    private int minimumThreshold;
    private boolean lowStock;

    public InventorySummaryResponse() {
    }

    public InventorySummaryResponse(String bloodGroup, String rhFactor, ComponentType componentType, long availableUnits, long quarantinedUnits, long reservedUnits, int minimumThreshold) {
        this.bloodGroup = bloodGroup;
        this.rhFactor = rhFactor;
        this.componentType = componentType;
        this.availableUnits = availableUnits;
        this.quarantinedUnits = quarantinedUnits;
        this.reservedUnits = reservedUnits;
        this.minimumThreshold = minimumThreshold;
        this.lowStock = availableUnits < minimumThreshold;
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

    public long getAvailableUnits() {
        return availableUnits;
    }

    public void setAvailableUnits(long availableUnits) {
        this.availableUnits = availableUnits;
        this.lowStock = this.availableUnits < this.minimumThreshold;
    }

    public long getQuarantinedUnits() {
        return quarantinedUnits;
    }

    public void setQuarantinedUnits(long quarantinedUnits) {
        this.quarantinedUnits = quarantinedUnits;
    }

    public long getReservedUnits() {
        return reservedUnits;
    }

    public void setReservedUnits(long reservedUnits) {
        this.reservedUnits = reservedUnits;
    }

    public int getMinimumThreshold() {
        return minimumThreshold;
    }

    public void setMinimumThreshold(int minimumThreshold) {
        this.minimumThreshold = minimumThreshold;
        this.lowStock = this.availableUnits < this.minimumThreshold;
    }

    public boolean isLowStock() {
        return lowStock;
    }

    public void setLowStock(boolean lowStock) {
        this.lowStock = lowStock;
    }
}
