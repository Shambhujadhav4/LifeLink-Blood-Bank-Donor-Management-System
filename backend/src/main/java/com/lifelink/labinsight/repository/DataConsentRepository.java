package com.lifelink.labinsight.repository;

import com.lifelink.labinsight.model.DataConsent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DataConsentRepository extends JpaRepository<DataConsent, UUID> {
    List<DataConsent> findByPatientId(UUID patientId);
    Optional<DataConsent> findByPatientIdAndConsentType(UUID patientId, String consentType);
}
