package com.lifelink.labinsight.repository;

import com.lifelink.labinsight.model.LabTestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LabTestResultRepository extends JpaRepository<LabTestResult, UUID> {
    List<LabTestResult> findByReportId(UUID reportId);
    List<LabTestResult> findByReportIdOrderByRawTestNameAsc(UUID reportId);
}
