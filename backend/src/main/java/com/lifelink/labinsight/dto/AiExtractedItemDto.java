package com.lifelink.labinsight.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.lifelink.labinsight.model.ComputedFlag;

import java.math.BigDecimal;

public class AiExtractedItemDto {

    @JsonProperty("raw_test_name")
    private String rawTestName;

    @JsonProperty("canonical_test_code")
    private String canonicalTestCode;

    @JsonProperty("loinc_code")
    private String loincCode;

    @JsonProperty("raw_value")
    private String rawValue;

    @JsonProperty("numeric_value")
    private BigDecimal numericValue;

    @JsonProperty("raw_unit")
    private String rawUnit;

    @JsonProperty("normalized_value")
    private BigDecimal normalizedValue;

    @JsonProperty("normalized_unit")
    private String normalizedUnit;

    @JsonProperty("ref_range_low")
    private BigDecimal refRangeLow;

    @JsonProperty("ref_range_high")
    private BigDecimal refRangeHigh;

    @JsonProperty("ref_range_text")
    private String refRangeText;

    @JsonProperty("original_lab_flag")
    private String originalLabFlag;

    @JsonProperty("computed_flag")
    private ComputedFlag computedFlag = ComputedFlag.UNKNOWN_REFERENCE_RANGE;

    @JsonProperty("testing_method")
    private String testingMethod;

    @JsonProperty("confidence_score")
    private BigDecimal confidenceScore = BigDecimal.ONE;

    public AiExtractedItemDto() {
    }

    public String getRawTestName() {
        return rawTestName;
    }

    public void setRawTestName(String rawTestName) {
        this.rawTestName = rawTestName;
    }

    public String getCanonicalTestCode() {
        return canonicalTestCode;
    }

    public void setCanonicalTestCode(String canonicalTestCode) {
        this.canonicalTestCode = canonicalTestCode;
    }

    public String getLoincCode() {
        return loincCode;
    }

    public void setLoincCode(String loincCode) {
        this.loincCode = loincCode;
    }

    public String getRawValue() {
        return rawValue;
    }

    public void setRawValue(String rawValue) {
        this.rawValue = rawValue;
    }

    public BigDecimal getNumericValue() {
        return numericValue;
    }

    public void setNumericValue(BigDecimal numericValue) {
        this.numericValue = numericValue;
    }

    public String getRawUnit() {
        return rawUnit;
    }

    public void setRawUnit(String rawUnit) {
        this.rawUnit = rawUnit;
    }

    public BigDecimal getNormalizedValue() {
        return normalizedValue;
    }

    public void setNormalizedValue(BigDecimal normalizedValue) {
        this.normalizedValue = normalizedValue;
    }

    public String getNormalizedUnit() {
        return normalizedUnit;
    }

    public void setNormalizedUnit(String normalizedUnit) {
        this.normalizedUnit = normalizedUnit;
    }

    public BigDecimal getRefRangeLow() {
        return refRangeLow;
    }

    public void setRefRangeLow(BigDecimal refRangeLow) {
        this.refRangeLow = refRangeLow;
    }

    public BigDecimal getRefRangeHigh() {
        return refRangeHigh;
    }

    public void setRefRangeHigh(BigDecimal refRangeHigh) {
        this.refRangeHigh = refRangeHigh;
    }

    public String getRefRangeText() {
        return refRangeText;
    }

    public void setRefRangeText(String refRangeText) {
        this.refRangeText = refRangeText;
    }

    public String getOriginalLabFlag() {
        return originalLabFlag;
    }

    public void setOriginalLabFlag(String originalLabFlag) {
        this.originalLabFlag = originalLabFlag;
    }

    public ComputedFlag getComputedFlag() {
        return computedFlag;
    }

    public void setComputedFlag(ComputedFlag computedFlag) {
        this.computedFlag = computedFlag;
    }

    public String getTestingMethod() {
        return testingMethod;
    }

    public void setTestingMethod(String testingMethod) {
        this.testingMethod = testingMethod;
    }

    public BigDecimal getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(BigDecimal confidenceScore) {
        this.confidenceScore = confidenceScore;
    }
}
