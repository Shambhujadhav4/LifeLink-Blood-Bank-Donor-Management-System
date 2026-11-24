package com.lifelink.request.repository;

import com.lifelink.hospital.model.HospitalProfile;
import com.lifelink.request.model.BloodRequest;
import com.lifelink.request.model.BloodRequestStatus;
import com.lifelink.request.model.RequestUrgency;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BloodRequestRepository extends JpaRepository<BloodRequest, UUID> {

    @Query("SELECT r FROM BloodRequest r WHERE " +
           "(:hospital IS NULL OR r.hospital = :hospital) AND " +
           "(:status IS NULL OR r.status = :status) AND " +
           "(:urgency IS NULL OR r.urgency = :urgency)")
    Page<BloodRequest> searchRequests(
            @Param("hospital") HospitalProfile hospital,
            @Param("status") BloodRequestStatus status,
            @Param("urgency") RequestUrgency urgency,
            Pageable pageable
    );

    Page<BloodRequest> findByHospitalOrderByRequestDateDesc(HospitalProfile hospital, Pageable pageable);

    Page<BloodRequest> findByHospitalAndStatusOrderByRequestDateDesc(
            HospitalProfile hospital,
            BloodRequestStatus status,
            Pageable pageable
    );

    long countByStatus(BloodRequestStatus status);
}
