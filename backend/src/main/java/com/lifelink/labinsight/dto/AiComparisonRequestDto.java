package com.lifelink.labinsight.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public class AiComparisonRequestDto {

    @JsonProperty("baseline_report_id")
    private String baselineReportId;

    @JsonProperty("comparative_report_id")
    private String comparativeReportId;

    @JsonProperty("baseline_items")
    private List<Map<String, Object>> baselineItems;

    @JsonProperty("comparative_items")
    private List<Map<String, Object>> comparativeItems;

    public AiComparisonRequestDto() {
    }

    public AiComparisonRequestDto(String baselineReportId, String comparativeReportId, List<Map<String, Object>> baselineItems, List<Map<String, Object>> comparativeItems) {
        this.baselineReportId = baselineReportId;
        this.comparativeReportId = comparativeReportId;
        this.baselineItems = baselineItems;
        this.comparativeItems = comparativeItems;
    }

    public String getBaselineReportId() {
        return baselineReportId;
    }

    public void setBaselineReportId(String baselineReportId) {
        this.baselineReportId = baselineReportId;
    }

    public String getComparativeReportId() {
        return comparativeReportId;
    }

    public void setComparativeReportId(String comparativeReportId) {
        this.comparativeReportId = comparativeReportId;
    }

    public List<Map<String, Object>> getBaselineItems() {
        return baselineItems;
    }

    public void setBaselineItems(List<Map<String, Object>> baselineItems) {
        this.baselineItems = baselineItems;
    }

    public List<Map<String, Object>> getComparativeItems() {
        return comparativeItems;
    }

    public void setComparativeItems(List<Map<String, Object>> comparativeItems) {
        this.comparativeItems = comparativeItems;
    }
}
