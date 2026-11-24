package com.lifelink.report.controller;

import com.lifelink.report.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/reports")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Reporting & CSV Analytics", description = "Endpoints for exporting inventory, donation, and requisition audit logs in CSV format")
public class AdminReportController {

    private final ReportService reportService;

    public AdminReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping(value = "/inventory/csv", produces = "text/csv")
    @Operation(summary = "Export current blood inventory matrix and alert levels as CSV")
    public ResponseEntity<byte[]> exportInventoryCsv() {
        byte[] csvData = reportService.exportInventorySummaryCsv();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"lifelink-inventory-summary.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvData);
    }

    @GetMapping(value = "/donations/csv", produces = "text/csv")
    @Operation(summary = "Export comprehensive historical donation collections as CSV")
    public ResponseEntity<byte[]> exportDonationsCsv() {
        byte[] csvData = reportService.exportDonationsCsv();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"lifelink-donations-report.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvData);
    }

    @GetMapping(value = "/requests/csv", produces = "text/csv")
    @Operation(summary = "Export hospital requisition log and fulfillment metrics as CSV")
    public ResponseEntity<byte[]> exportRequestsCsv() {
        byte[] csvData = reportService.exportRequestsCsv();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"lifelink-hospital-requests.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvData);
    }
}
