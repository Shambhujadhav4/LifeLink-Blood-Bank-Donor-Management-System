package com.lifelink.donor.dto.response;

import java.time.LocalDate;
import java.util.List;

public class DonorEligibilityResponse {

    private boolean eligible;
    private String eligibilityStatus;
    private LocalDate nextEligibleDate;
    private long daysUntilEligible;
    private List<String> reasons;

    public DonorEligibilityResponse() {
    }

    public DonorEligibilityResponse(boolean eligible, String eligibilityStatus, LocalDate nextEligibleDate, long daysUntilEligible, List<String> reasons) {
        this.eligible = eligible;
        this.eligibilityStatus = eligibilityStatus;
        this.nextEligibleDate = nextEligibleDate;
        this.daysUntilEligible = daysUntilEligible;
        this.reasons = reasons;
    }

    public boolean isEligible() {
        return eligible;
    }

    public void setEligible(boolean eligible) {
        this.eligible = eligible;
    }

    public String getEligibilityStatus() {
        return eligibilityStatus;
    }

    public void setEligibilityStatus(String eligibilityStatus) {
        this.eligibilityStatus = eligibilityStatus;
    }

    public LocalDate getNextEligibleDate() {
        return nextEligibleDate;
    }

    public void setNextEligibleDate(LocalDate nextEligibleDate) {
        this.nextEligibleDate = nextEligibleDate;
    }

    public long getDaysUntilEligible() {
        return daysUntilEligible;
    }

    public void setDaysUntilEligible(long daysUntilEligible) {
        this.daysUntilEligible = daysUntilEligible;
    }

    public List<String> getReasons() {
        return reasons;
    }

    public void setReasons(List<String> reasons) {
        this.reasons = reasons;
    }
}
