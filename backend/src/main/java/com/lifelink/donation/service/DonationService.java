package com.lifelink.donation.service;

import com.lifelink.common.exception.BadRequestException;
import com.lifelink.common.exception.ConflictException;
import com.lifelink.common.exception.ResourceNotFoundException;
import com.lifelink.donation.dto.DonationResponse;
import com.lifelink.donation.dto.RecordDonationRequest;
import com.lifelink.donation.model.Donation;
import com.lifelink.donation.repository.DonationRepository;
import com.lifelink.donor.model.DonorProfile;
import com.lifelink.donor.repository.DonorProfileRepository;
import com.lifelink.inventory.service.BloodInventoryService;
import com.lifelink.screening.model.DonationScreening;
import com.lifelink.screening.model.ScreeningOutcome;
import com.lifelink.screening.repository.DonationScreeningRepository;
import com.lifelink.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class DonationService {

    private final DonationRepository donationRepository;
    private final DonationScreeningRepository screeningRepository;
    private final DonorProfileRepository donorProfileRepository;
    private final BloodInventoryService bloodInventoryService;

    public DonationService(
            DonationRepository donationRepository,
            DonationScreeningRepository screeningRepository,
            DonorProfileRepository donorProfileRepository,
            BloodInventoryService bloodInventoryService) {
        this.donationRepository = donationRepository;
        this.screeningRepository = screeningRepository;
        this.donorProfileRepository = donorProfileRepository;
        this.bloodInventoryService = bloodInventoryService;
    }

    @Transactional
    public DonationResponse recordDonation(RecordDonationRequest request, User staff) {
        DonationScreening screening = screeningRepository.findById(request.getScreeningId())
                .orElseThrow(() -> new ResourceNotFoundException("DonationScreening", "id", request.getScreeningId()));

        if (screening.getScreeningOutcome() != ScreeningOutcome.PASS) {
            throw new BadRequestException("Phlebotomy collection cannot proceed: Donor medical screening outcome was " + screening.getScreeningOutcome());
        }

        if (donationRepository.existsByScreeningId(screening.getId())) {
            throw new ConflictException("A blood donation collection has already been logged for this screening session.");
        }

        DonorProfile donor = screening.getDonor();

        Donation donation = new Donation();
        donation.setScreening(screening);
        donation.setDonor(donor);
        donation.setRecordedBy(staff);
        donation.setVolumeMl(request.getVolumeMl());
        donation.setDonationType(request.getDonationType());
        donation.setNotes(request.getNotes());

        donation = donationRepository.save(donation);

        // Update Donor Profile statistics
        donor.setLastDonationDate(LocalDate.now());
        donor.setTotalDonations(donor.getTotalDonations() + 1);
        donorProfileRepository.save(donor);

        // Automatically create blood unit(s) in QUARANTINED status pending laboratory release review
        bloodInventoryService.createInitialUnitsForDonation(donation, "Quarantine-Storage-A1");

        return mapToResponse(donation);
    }

    @Transactional(readOnly = true)
    public Page<DonationResponse> getDonorDonations(User donorUser, Pageable pageable) {
        DonorProfile donor = donorProfileRepository.findByUser(donorUser)
                .orElseThrow(() -> new ResourceNotFoundException("DonorProfile", "userId", donorUser.getId()));

        return donationRepository.findByDonorOrderByDonationDateDesc(donor, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<DonationResponse> getAllDonations(Pageable pageable) {
        return donationRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public DonationResponse getDonationById(UUID id) {
        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Donation", "id", id));
        return mapToResponse(donation);
    }

    private DonationResponse mapToResponse(Donation d) {
        DonationResponse res = new DonationResponse();
        res.setId(d.getId());
        res.setScreeningId(d.getScreening().getId());
        res.setDonorId(d.getDonor().getId());
        res.setDonorName(d.getDonor().getFirstName() + " " + d.getDonor().getLastName());
        res.setDonorBloodGroup(d.getDonor().getBloodGroup() != null ? d.getDonor().getBloodGroup() + (d.getDonor().getRhFactor() != null ? d.getDonor().getRhFactor() : "") : "Unknown");
        res.setDonationDate(d.getDonationDate());
        res.setVolumeMl(d.getVolumeMl());
        res.setDonationType(d.getDonationType());
        res.setRecordedById(d.getRecordedBy().getId());
        res.setRecordedByName(d.getRecordedBy().getEmail());
        res.setNotes(d.getNotes());
        return res;
    }
}
