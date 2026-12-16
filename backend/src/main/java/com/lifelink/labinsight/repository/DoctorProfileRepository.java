package com.lifelink.labinsight.repository;

import com.lifelink.labinsight.model.DoctorProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, UUID> {
    Optional<DoctorProfile> findByUserId(UUID userId);
    Optional<DoctorProfile> findByMedicalLicenseNumber(String medicalLicenseNumber);
    Page<DoctorProfile> findByHospitalId(UUID hospitalId, Pageable pageable);
}
