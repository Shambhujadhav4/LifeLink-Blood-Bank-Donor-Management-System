package com.lifelink.labinsight.repository;

import com.lifelink.labinsight.model.LabComparison;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LabComparisonRepository extends JpaRepository<LabComparison, UUID> {
    Page<LabComparison> findByPatientId(UUID patientId, Pageable pageable);
    Optional<LabComparison> findByBaselineReportIdAndComparativeReportId(UUID baselineReportId, UUID comparativeReportId);
}
