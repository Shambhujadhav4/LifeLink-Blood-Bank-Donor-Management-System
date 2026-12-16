package com.lifelink.labinsight.repository;

import com.lifelink.labinsight.model.AnalysisFinding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AnalysisFindingRepository extends JpaRepository<AnalysisFinding, UUID> {
    List<AnalysisFinding> findByAnalysisId(UUID analysisId);
}
