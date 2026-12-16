package com.lifelink.labinsight.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

public class AiAnalysisRequestDto {

    @JsonProperty("report_id")
    private String reportId;

    @JsonProperty("patient_id")
    private String patientId;

    @JsonProperty("items")
    private List<AiExtractedItemDto> items = new ArrayList<>();

    public AiAnalysisRequestDto() {
    }

    public AiAnalysisRequestDto(String reportId, String patientId, List<AiExtractedItemDto> items) {
        this.reportId = reportId;
        this.patientId = patientId;
        this.items = items;
    }

    public String getReportId() {
        return reportId;
    }

    public void setReportId(String reportId) {
        this.reportId = reportId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public List<AiExtractedItemDto> getItems() {
        return items;
    }

    public void setItems(List<AiExtractedItemDto> items) {
        this.items = items;
    }
}
