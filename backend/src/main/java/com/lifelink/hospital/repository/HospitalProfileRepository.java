package com.lifelink.hospital.repository;

import com.lifelink.hospital.model.HospitalProfile;
import com.lifelink.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface HospitalProfileRepository extends JpaRepository<HospitalProfile, UUID> {

    Optional<HospitalProfile> findByUser(User user);

    Optional<HospitalProfile> findByUserId(UUID userId);

    boolean existsByLicenseNumber(String licenseNumber);

    @Query("SELECT h FROM HospitalProfile h WHERE " +
           "(:status IS NULL OR h.verificationStatus = :status) AND " +
           "(:search IS NULL OR LOWER(h.hospitalName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(h.licenseNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(h.city) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<HospitalProfile> searchHospitals(
            @Param("search") String search,
            @Param("status") String status,
            Pageable pageable
    );
}
