package com.lifelink.labinsight.service;

import com.lifelink.labinsight.dto.ConfirmResultsRequest;
import com.lifelink.labinsight.dto.LabReportDetailDto;
import com.lifelink.labinsight.dto.LabReportSummaryDto;
import com.lifelink.labinsight.model.LabReportStatus;
import com.lifelink.user.model.User;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface LabReportService {
    LabReportDetailDto uploadReport(MultipartFile file, UUID patientId, User currentUser);
    LabReportDetailDto getReportById(UUID reportId, User currentUser);
    Resource getReportFileResource(UUID reportId, User currentUser);
    String getReportFileMimeType(UUID reportId, User currentUser);
    String getReportOriginalFileName(UUID reportId, User currentUser);
    Page<LabReportSummaryDto> listReports(UUID patientId, LabReportStatus status, Pageable pageable, User currentUser);
    LabReportDetailDto confirmResults(UUID reportId, ConfirmResultsRequest request, User currentUser);
    LabReportDetailDto reprocessReport(UUID reportId, User currentUser);
}
