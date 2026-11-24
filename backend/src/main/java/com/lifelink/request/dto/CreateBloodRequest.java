package com.lifelink.request.dto;

import com.lifelink.request.model.RequestUrgency;
import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public class CreateBloodRequest {

    @NotNull(message = "Urgency level is required (NORMAL, URGENT, EMERGENCY)")
    private RequestUrgency urgency = RequestUrgency.NORMAL;

    @NotNull(message = "Required by date is required")
    @FutureOrPresent(message = "Required by date cannot be in the past")
    private LocalDate requiredByDate;

    @NotEmpty(message = "At least one blood request item must be specified")
    @Valid
    private List<CreateBloodRequestItem> items;

    public CreateBloodRequest() {
    }

    public RequestUrgency getUrgency() {
        return urgency;
    }

    public void setUrgency(RequestUrgency urgency) {
        this.urgency = urgency;
    }

    public LocalDate getRequiredByDate() {
        return requiredByDate;
    }

    public void setRequiredByDate(LocalDate requiredByDate) {
        this.requiredByDate = requiredByDate;
    }

    public List<CreateBloodRequestItem> getItems() {
        return items;
    }

    public void setItems(List<CreateBloodRequestItem> items) {
        this.items = items;
    }
}
