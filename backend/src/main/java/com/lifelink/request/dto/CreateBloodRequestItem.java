package com.lifelink.request.dto;

import com.lifelink.inventory.model.ComponentType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class CreateBloodRequestItem {

    @NotBlank(message = "Blood group is required")
    @Pattern(regexp = "^(A|B|AB|O)$", message = "Blood group must be A, B, AB, or O")
    private String bloodGroup;

    @NotBlank(message = "Rh factor is required")
    @Pattern(regexp = "^(POSITIVE|NEGATIVE)$", message = "Rh factor must be POSITIVE or NEGATIVE")
    private String rhFactor;

    @NotNull(message = "Component type is required")
    private ComponentType componentType;

    @Min(value = 1, message = "Requested quantity must be at least 1 unit")
    private int quantityRequested;

    private String notes;

    public CreateBloodRequestItem() {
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

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
