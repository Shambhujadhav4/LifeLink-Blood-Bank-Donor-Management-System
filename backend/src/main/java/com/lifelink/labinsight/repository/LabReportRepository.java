package com.lifelink.labinsight.repository;

import com.lifelink.labinsight.model.LabReport;
import com.lifelink.labinsight.model.LabReportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LabReportRepository extends JpaRepository<LabReport, UUID> {
    Page<LabReport> findByPatientId(UUID patientId, Pageable pageable);
    Page<LabReport> findByPatientIdAndStatus(UUID patientId, LabReportStatus status, Pageable pageable);
    Page<LabReport> findByStatus(LabReportStatus status, Pageable pageable);
    List<LabReport> findByPatientIdOrderByCollectionDateDesc(UUID patientId);
    Optional<LabReport> findByFileChecksumSha256(String fileChecksumSha256);
}
