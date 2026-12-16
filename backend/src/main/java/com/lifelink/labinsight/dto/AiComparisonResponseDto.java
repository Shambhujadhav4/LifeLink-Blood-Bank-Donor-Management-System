package com.lifelink.labinsight.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

public class AiComparisonResponseDto {

    @JsonProperty("matching_tests_count")
    private int matchingTestsCount;

    @JsonProperty("matching_tests_delta")
    private List<TestComparisonItemDto> matchingTestsDelta = new ArrayList<>();

    @JsonProperty("significant_discrepancies")
    private List<String> significantDiscrepancies = new ArrayList<>();

    @JsonProperty("clinical_divergence_summary")
    private String clinicalDivergenceSummary;

    public AiComparisonResponseDto() {
    }

    public int getMatchingTestsCount() {
        return matchingTestsCount;
    }

    public void setMatchingTestsCount(int matchingTestsCount) {
        this.matchingTestsCount = matchingTestsCount;
    }

    public List<TestComparisonItemDto> getMatchingTestsDelta() {
        return matchingTestsDelta;
    }

    public void setMatchingTestsDelta(List<TestComparisonItemDto> matchingTestsDelta) {
        this.matchingTestsDelta = matchingTestsDelta;
    }

    public List<String> getSignificantDiscrepancies() {
        return significantDiscrepancies;
    }

    public void setSignificantDiscrepancies(List<String> significantDiscrepancies) {
        this.significantDiscrepancies = significantDiscrepancies;
    }

    public String getClinicalDivergenceSummary() {
        return clinicalDivergenceSummary;
    }

    public void setClinicalDivergenceSummary(String clinicalDivergenceSummary) {
        this.clinicalDivergenceSummary = clinicalDivergenceSummary;
    }
}
