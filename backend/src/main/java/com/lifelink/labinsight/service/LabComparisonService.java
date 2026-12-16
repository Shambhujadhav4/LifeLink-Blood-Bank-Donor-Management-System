package com.lifelink.labinsight.service;

import com.lifelink.labinsight.dto.CompareReportsRequest;
import com.lifelink.labinsight.dto.LabComparisonResponseDto;
import com.lifelink.labinsight.dto.LabComparisonSummaryDto;
import com.lifelink.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface LabComparisonService {
    LabComparisonResponseDto compareReports(CompareReportsRequest request, User currentUser);
    LabComparisonResponseDto getComparisonById(UUID comparisonId, User currentUser);
    Page<LabComparisonSummaryDto> listComparisons(UUID patientId, Pageable pageable, User currentUser);
}
