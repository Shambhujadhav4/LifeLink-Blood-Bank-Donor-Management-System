package com.lifelink.labinsight.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TestComparisonItemDto {

    @JsonProperty("canonical_test_code")
    private String canonicalTestCode;

    @JsonProperty("display_name")
    private String displayName;

    @JsonProperty("baseline_value")
    private BigDecimal baselineValue;

    @JsonProperty("baseline_unit")
    private String baselineUnit;

    @JsonProperty("baseline_ref_range")
    private String baselineRefRange;

    @JsonProperty("baseline_date")
    private LocalDate baselineDate;

    @JsonProperty("comparative_value")
    private BigDecimal comparativeValue;

    @JsonProperty("comparative_unit")
    private String comparativeUnit;

    @JsonProperty("comparative_ref_range")
    private String comparativeRefRange;

    @JsonProperty("comparative_date")
    private LocalDate comparativeDate;

    @JsonProperty("absolute_change")
    private BigDecimal absoluteChange;

    @JsonProperty("percentage_change")
    private BigDecimal percentageChange;

    @JsonProperty("is_statistically_significant")
    private boolean statisticallySignificant;

    @JsonProperty("methodological_discrepancy_warning")
    private String methodologicalDiscrepancyWarning;

    public TestComparisonItemDto() {
    }

    public String getCanonicalTestCode() {
        return canonicalTestCode;
    }

    public void setCanonicalTestCode(String canonicalTestCode) {
        this.canonicalTestCode = canonicalTestCode;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public BigDecimal getBaselineValue() {
        return baselineValue;
    }

    public void setBaselineValue(BigDecimal baselineValue) {
        this.baselineValue = baselineValue;
    }

    public String getBaselineUnit() {
        return baselineUnit;
    }

    public void setBaselineUnit(String baselineUnit) {
        this.baselineUnit = baselineUnit;
    }

    public String getBaselineRefRange() {
        return baselineRefRange;
    }

    public void setBaselineRefRange(String baselineRefRange) {
        this.baselineRefRange = baselineRefRange;
    }

    public LocalDate getBaselineDate() {
        return baselineDate;
    }

    public void setBaselineDate(LocalDate baselineDate) {
        this.baselineDate = baselineDate;
    }

    public BigDecimal getComparativeValue() {
        return comparativeValue;
    }

    public void setComparativeValue(BigDecimal comparativeValue) {
        this.comparativeValue = comparativeValue;
    }

    public String getComparativeUnit() {
        return comparativeUnit;
    }

    public void setComparativeUnit(String comparativeUnit) {
        this.comparativeUnit = comparativeUnit;
    }

    public String getComparativeRefRange() {
        return comparativeRefRange;
    }

    public void setComparativeRefRange(String comparativeRefRange) {
        this.comparativeRefRange = comparativeRefRange;
    }

    public LocalDate getComparativeDate() {
        return comparativeDate;
    }

    public void setComparativeDate(LocalDate comparativeDate) {
        this.comparativeDate = comparativeDate;
    }

    public BigDecimal getAbsoluteChange() {
        return absoluteChange;
    }

    public void setAbsoluteChange(BigDecimal absoluteChange) {
        this.absoluteChange = absoluteChange;
    }

    public BigDecimal getPercentageChange() {
        return percentageChange;
    }

    public void setPercentageChange(BigDecimal percentageChange) {
        this.percentageChange = percentageChange;
    }

    public boolean isStatisticallySignificant() {
        return statisticallySignificant;
    }

    public void setStatisticallySignificant(boolean statisticallySignificant) {
        this.statisticallySignificant = statisticallySignificant;
    }

    public String getMethodologicalDiscrepancyWarning() {
        return methodologicalDiscrepancyWarning;
    }

    public void setMethodologicalDiscrepancyWarning(String methodologicalDiscrepancyWarning) {
        this.methodologicalDiscrepancyWarning = methodologicalDiscrepancyWarning;
    }
}
