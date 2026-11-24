package com.lifelink.request.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class IssueBloodUnitRequest {

    @NotBlank(message = "Recipient reference (Patient name / MRN / ID) is mandatory")
    @Size(min = 2, max = 255, message = "Recipient reference must be between 2 and 255 characters")
    private String recipientReference;

    private String clinicalNotes;

    public IssueBloodUnitRequest() {
    }

    public IssueBloodUnitRequest(String recipientReference, String clinicalNotes) {
        this.recipientReference = recipientReference;
        this.clinicalNotes = clinicalNotes;
    }

    public String getRecipientReference() {
        return recipientReference;
    }

    public void setRecipientReference(String recipientReference) {
        this.recipientReference = recipientReference;
    }

    public String getClinicalNotes() {
        return clinicalNotes;
    }

    public void setClinicalNotes(String clinicalNotes) {
        this.clinicalNotes = clinicalNotes;
    }
}
