package com.lifelink.labinsight.repository;

import com.lifelink.labinsight.model.LabAnalysis;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LabAnalysisRepository extends JpaRepository<LabAnalysis, UUID> {
    Optional<LabAnalysis> findByReportId(UUID reportId);

    @Query("SELECT a FROM LabAnalysis a WHERE NOT EXISTS (" +
           "SELECT r FROM ClinicianReview r WHERE r.analysis = a AND r.reviewStatus = com.lifelink.labinsight.model.ReviewStatus.APPROVED)")
    Page<LabAnalysis> findPendingReviewAnalyses(Pageable pageable);
}
