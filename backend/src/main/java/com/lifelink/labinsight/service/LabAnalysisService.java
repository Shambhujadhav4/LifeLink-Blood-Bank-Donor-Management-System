package com.lifelink.labinsight.service;

import com.lifelink.labinsight.dto.ClinicianReviewDto;
import com.lifelink.labinsight.dto.LabAnalysisDetailDto;
import com.lifelink.labinsight.dto.SubmitReviewRequest;
import com.lifelink.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface LabAnalysisService {
    LabAnalysisDetailDto analyzeReport(UUID reportId, User currentUser);
    LabAnalysisDetailDto getAnalysisByReportId(UUID reportId, User currentUser);
    LabAnalysisDetailDto getAnalysisById(UUID analysisId, User currentUser);
    ClinicianReviewDto submitReview(UUID analysisId, SubmitReviewRequest request, User currentUser);
    Page<LabAnalysisDetailDto> listPendingDoctorReviews(Pageable pageable, User currentUser);
}
