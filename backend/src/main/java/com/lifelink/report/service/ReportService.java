package com.lifelink.report.service;

import com.lifelink.donation.model.Donation;
import com.lifelink.donation.repository.DonationRepository;
import com.lifelink.inventory.dto.InventorySummaryResponse;
import com.lifelink.inventory.service.BloodInventoryService;
import com.lifelink.request.model.BloodRequest;
import com.lifelink.request.repository.BloodRequestRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReportService {

    private final BloodInventoryService bloodInventoryService;
    private final DonationRepository donationRepository;
    private final BloodRequestRepository bloodRequestRepository;

    public ReportService(
            BloodInventoryService bloodInventoryService,
            DonationRepository donationRepository,
            BloodRequestRepository bloodRequestRepository) {
        this.bloodInventoryService = bloodInventoryService;
        this.donationRepository = donationRepository;
        this.bloodRequestRepository = bloodRequestRepository;
    }

    @Transactional(readOnly = true)
    public byte[] exportInventorySummaryCsv() {
        List<InventorySummaryResponse> summaries = bloodInventoryService.getInventorySummary();

        StringBuilder csv = new StringBuilder();
        csv.append("Blood Group,Rh Factor,Component Type,Available Units,Quarantined Units,Reserved Units,Minimum Threshold,Alert Status\n");

        for (InventorySummaryResponse s : summaries) {
            String alert = s.isLowStock() ? "LOW_STOCK_WARNING" : "NORMAL";
            csv.append(escape(s.getBloodGroup())).append(",")
               .append(escape(s.getRhFactor())).append(",")
               .append(escape(s.getComponentType().name())).append(",")
               .append(s.getAvailableUnits()).append(",")
               .append(s.getQuarantinedUnits()).append(",")
               .append(s.getReservedUnits()).append(",")
               .append(s.getMinimumThreshold()).append(",")
               .append(alert).append("\n");
        }

        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Transactional(readOnly = true)
    public byte[] exportDonationsCsv() {
        List<Donation> donations = donationRepository.findAll();

        StringBuilder csv = new StringBuilder();
        csv.append("Donation ID,Donor Name,Blood Group,Donation Date,Volume (ml),Donation Type,Notes\n");

        for (Donation d : donations) {
            String donorName = d.getDonor().getFirstName() + " " + d.getDonor().getLastName();
            String bloodGroup = (d.getDonor().getBloodGroup() != null ? d.getDonor().getBloodGroup() : "") +
                                (d.getDonor().getRhFactor() != null ? (" " + d.getDonor().getRhFactor()) : "");

            csv.append(d.getId()).append(",")
               .append(escape(donorName)).append(",")
               .append(escape(bloodGroup)).append(",")
               .append(d.getDonationDate()).append(",")
               .append(d.getVolumeMl()).append(",")
               .append(escape(d.getDonationType().name())).append(",")
               .append(escape(d.getNotes() != null ? d.getNotes() : "")).append("\n");
        }

        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Transactional(readOnly = true)
    public byte[] exportRequestsCsv() {
        List<BloodRequest> requests = bloodRequestRepository.findAll();

        StringBuilder csv = new StringBuilder();
        csv.append("Request ID,Hospital Name,Hospital City,Urgency,Status,Request Date,Required By Date,Admin Notes\n");

        for (BloodRequest r : requests) {
            csv.append(r.getId()).append(",")
               .append(escape(r.getHospital().getHospitalName())).append(",")
               .append(escape(r.getHospital().getCity())).append(",")
               .append(escape(r.getUrgency().name())).append(",")
               .append(escape(r.getStatus().name())).append(",")
               .append(r.getRequestDate()).append(",")
               .append(r.getRequiredByDate()).append(",")
               .append(escape(r.getAdminNotes() != null ? r.getAdminNotes() : "")).append("\n");
        }

        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
