package com.lifelink.labinsight.dto;

import com.lifelink.labinsight.model.ComputedFlag;

import java.math.BigDecimal;
import java.util.UUID;

public class LabTestResultDto {
    private UUID id;
    private String rawTestName;
    private String canonicalTestCode;
    private String loincCode;
    private String rawValue;
    private BigDecimal numericValue;
    private String rawUnit;
    private BigDecimal normalizedValue;
    private String normalizedUnit;
    private BigDecimal refRangeLow;
    private BigDecimal refRangeHigh;
    private String refRangeText;
    private String originalLabFlag;
    private ComputedFlag computedFlag;
    private String testingMethod;
    private boolean manuallyCorrected;
    private BigDecimal confidenceScore;

    public LabTestResultDto() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public boolean isManuallyCorrected() {
        return manuallyCorrected;
    }

    public void setManuallyCorrected(boolean manuallyCorrected) {
        this.manuallyCorrected = manuallyCorrected;
    }

    public BigDecimal getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(BigDecimal confidenceScore) {
        this.confidenceScore = confidenceScore;
    }
}
