package com.lifelink.inventory.dto;

import com.lifelink.inventory.model.ComponentType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class StockThresholdRequest {

    @NotBlank(message = "Blood group is required")
    @Pattern(regexp = "^(A|B|AB|O)$", message = "Blood group must be A, B, AB, or O")
    private String bloodGroup;

    @NotBlank(message = "Rh factor is required")
    @Pattern(regexp = "^(POSITIVE|NEGATIVE)$", message = "Rh factor must be POSITIVE or NEGATIVE")
    private String rhFactor;

    @NotNull(message = "Component type is required")
    private ComponentType componentType;

    @Min(value = 1, message = "Minimum threshold must be at least 1 unit")
    private int minimumUnits;

    public StockThresholdRequest() {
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
