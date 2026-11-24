package com.lifelink.request.model;

import com.lifelink.common.model.BaseEntity;
import com.lifelink.hospital.model.HospitalProfile;
import com.lifelink.user.model.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "blood_request")
public class BloodRequest extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospital_id", nullable = false)
    private HospitalProfile hospital;

    @Column(name = "request_date", nullable = false)
    private Instant requestDate = Instant.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "urgency", nullable = false, length = 20)
    private RequestUrgency urgency = RequestUrgency.NORMAL;

    @Column(name = "required_by_date", nullable = false)
    private LocalDate requiredByDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private BloodRequestStatus status = BloodRequestStatus.PENDING;

    @Column(name = "admin_notes")
    private String adminNotes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BloodRequestItem> items = new ArrayList<>();

    public BloodRequest() {
    }

    public void addItem(BloodRequestItem item) {
        items.add(item);
        item.setRequest(this);
    }

    public void removeItem(BloodRequestItem item) {
        items.remove(item);
        item.setRequest(null);
    }

    public HospitalProfile getHospital() {
        return hospital;
    }

    public void setHospital(HospitalProfile hospital) {
        this.hospital = hospital;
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

    public User getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(User reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(Instant reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public List<BloodRequestItem> getItems() {
        return items;
    }

    public void setItems(List<BloodRequestItem> items) {
        this.items = items;
    }
}
