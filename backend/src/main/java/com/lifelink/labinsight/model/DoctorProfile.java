package com.lifelink.labinsight.model;

import com.lifelink.common.model.BaseEntity;
import com.lifelink.hospital.model.HospitalProfile;
import com.lifelink.user.model.User;
import jakarta.persistence.*;

@Entity
@Table(name = "doctor_profile")
public class DoctorProfile extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospital_id")
    private HospitalProfile hospital;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "medical_license_number", nullable = false, unique = true, length = 100)
    private String medicalLicenseNumber;

    @Column(name = "specialization", nullable = false, length = 100)
    private String specialization;

    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    public DoctorProfile() {
    }

    public DoctorProfile(User user, HospitalProfile hospital, String firstName, String lastName, String medicalLicenseNumber, String specialization, String phone) {
        this.user = user;
        this.hospital = hospital;
        this.firstName = firstName;
        this.lastName = lastName;
        this.medicalLicenseNumber = medicalLicenseNumber;
        this.specialization = specialization;
        this.phone = phone;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public HospitalProfile getHospital() {
        return hospital;
    }

    public void setHospital(HospitalProfile hospital) {
        this.hospital = hospital;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getMedicalLicenseNumber() {
        return medicalLicenseNumber;
    }

    public void setMedicalLicenseNumber(String medicalLicenseNumber) {
        this.medicalLicenseNumber = medicalLicenseNumber;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
