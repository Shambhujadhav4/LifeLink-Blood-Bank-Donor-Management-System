package com.lifelink.request.dto;

import jakarta.validation.constraints.Min;

import java.util.List;
import java.util.UUID;

public class ReserveUnitsRequest {

    @Min(value = 1, message = "Must reserve at least 1 unit")
    private Integer unitsToReserve;

    private List<UUID> specificUnitIds;

    public ReserveUnitsRequest() {
    }

    public Integer getUnitsToReserve() {
        return unitsToReserve;
    }

    public void setUnitsToReserve(Integer unitsToReserve) {
        this.unitsToReserve = unitsToReserve;
    }

    public List<UUID> getSpecificUnitIds() {
        return specificUnitIds;
    }

    public void setSpecificUnitIds(List<UUID> specificUnitIds) {
        this.specificUnitIds = specificUnitIds;
    }
}
