package com.lifelink.labinsight.model;

import com.lifelink.common.model.BaseEntity;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "lab_test_result")
public class LabTestResult extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false)
    private LabReport report;

    @Column(name = "raw_test_name", nullable = false)
    private String rawTestName;

    @Column(name = "canonical_test_code", length = 100)
    private String canonicalTestCode;

    @Column(name = "loinc_code", length = 20)
    private String loincCode;

    @Column(name = "raw_value", nullable = false, length = 100)
    private String rawValue;

    @Column(name = "numeric_value", precision = 12, scale = 4)
    private BigDecimal numericValue;

    @Column(name = "raw_unit", length = 50)
    private String rawUnit;

    @Column(name = "normalized_value", precision = 12, scale = 4)
    private BigDecimal normalizedValue;

    @Column(name = "normalized_unit", length = 50)
    private String normalizedUnit;

    @Column(name = "ref_range_low", precision = 12, scale = 4)
    private BigDecimal refRangeLow;

    @Column(name = "ref_range_high", precision = 12, scale = 4)
    private BigDecimal refRangeHigh;

    @Column(name = "ref_range_text")
    private String refRangeText;

    @Column(name = "original_lab_flag", length = 20)
    private String originalLabFlag;

    @Enumerated(EnumType.STRING)
    @Column(name = "computed_flag", nullable = false, length = 30)
    private ComputedFlag computedFlag = ComputedFlag.UNKNOWN_REFERENCE_RANGE;

    @Column(name = "testing_method", length = 150)
    private String testingMethod;

    @Column(name = "is_manually_corrected", nullable = false)
    private boolean manuallyCorrected = false;

    @Column(name = "confidence_score", nullable = false, precision = 4, scale = 3)
    private BigDecimal confidenceScore = BigDecimal.ONE;

    public LabTestResult() {
    }

    public LabReport getReport() {
        return report;
    }

    public void setReport(LabReport report) {
        this.report = report;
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
