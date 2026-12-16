package com.lifelink.labinsight.repository;

import com.lifelink.labinsight.model.ClinicianReview;
import com.lifelink.labinsight.model.ReviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ClinicianReviewRepository extends JpaRepository<ClinicianReview, UUID> {
    List<ClinicianReview> findByAnalysisId(UUID analysisId);
    Page<ClinicianReview> findByReviewStatus(ReviewStatus reviewStatus, Pageable pageable);
    Page<ClinicianReview> findByReviewerId(UUID reviewerId, Pageable pageable);
}
