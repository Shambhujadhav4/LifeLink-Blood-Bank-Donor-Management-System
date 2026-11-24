package com.lifelink.request.dto;

import com.lifelink.request.model.BloodRequestStatus;
import com.lifelink.request.model.RequestUrgency;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BloodRequestResponse {

    private UUID id;
    private UUID hospitalId;
    private String hospitalName;
    private String hospitalLicenseNumber;
    private String hospitalCity;
    private Instant requestDate;
    private RequestUrgency urgency;
    private LocalDate requiredByDate;
    private BloodRequestStatus status;
    private String adminNotes;
    private UUID reviewedById;
    private String reviewedByName;
    private Instant reviewedAt;
    private List<BloodRequestItemResponse> items = new ArrayList<>();

    public BloodRequestResponse() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getHospitalId() {
        return hospitalId;
    }

    public void setHospitalId(UUID hospitalId) {
        this.hospitalId = hospitalId;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public String getHospitalLicenseNumber() {
        return hospitalLicenseNumber;
    }

    public void setHospitalLicenseNumber(String hospitalLicenseNumber) {
        this.hospitalLicenseNumber = hospitalLicenseNumber;
    }

    public String getHospitalCity() {
        return hospitalCity;
    }

    public void setHospitalCity(String hospitalCity) {
        this.hospitalCity = hospitalCity;
    }

    public Instant getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(Instant requestDate) {
        this.requestDate = requestDate;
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

    public BloodRequestStatus getStatus() {
        return status;
    }

    public void setStatus(BloodRequestStatus status) {
        this.status = status;
    }

    public String getAdminNotes() {
        return adminNotes;
    }

    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }

    public UUID getReviewedById() {
        return reviewedById;
    }

    public void setReviewedById(UUID reviewedById) {
        this.reviewedById = reviewedById;
    }

    public String getReviewedByName() {
        return reviewedByName;
    }

    public void setReviewedByName(String reviewedByName) {
        this.reviewedByName = reviewedByName;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(Instant reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public List<BloodRequestItemResponse> getItems() {
        return items;
    }

    public void setItems(List<BloodRequestItemResponse> items) {
        this.items = items;
    }
}
