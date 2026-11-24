package com.lifelink.donor.service;

import com.lifelink.common.exception.ResourceNotFoundException;
import com.lifelink.donor.dto.request.UpdateDonorProfileRequest;
import com.lifelink.donor.dto.request.UpdateEligibilityRequest;
import com.lifelink.donor.dto.response.DonorEligibilityResponse;
import com.lifelink.donor.dto.response.DonorProfileResponse;
import com.lifelink.donor.model.DonorProfile;
import com.lifelink.donor.repository.DonorProfileRepository;
import com.lifelink.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class DonorService {

    private static final int MINIMUM_DONATION_INTERVAL_DAYS = 56; // 8 weeks standard whole blood interval
    private static final int MINIMUM_DONOR_AGE = 18;

    private final DonorProfileRepository donorProfileRepository;

    public DonorService(DonorProfileRepository donorProfileRepository) {
        this.donorProfileRepository = donorProfileRepository;
    }

    @Transactional(readOnly = true)
    public DonorProfileResponse getDonorProfile(User user) {
        DonorProfile profile = donorProfileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("DonorProfile", "userId", user.getId()));

        return mapToResponse(profile);
    }

    @Transactional
    public DonorProfileResponse updateDonorProfile(User user, UpdateDonorProfileRequest request) {
        DonorProfile profile = donorProfileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("DonorProfile", "userId", user.getId()));

        profile.setPhone(request.getPhone());
        if (request.getBloodGroup() != null && !request.getBloodGroup().isBlank()) {
            profile.setBloodGroup(request.getBloodGroup());
        }
        if (request.getRhFactor() != null && !request.getRhFactor().isBlank()) {
            profile.setRhFactor(request.getRhFactor());
        }
        profile.setAddressLine1(request.getAddressLine1());
        profile.setAddressLine2(request.getAddressLine2());
        profile.setCity(request.getCity());
        profile.setState(request.getState());
        profile.setZipCode(request.getZipCode());

        profile = donorProfileRepository.save(profile);
        return mapToResponse(profile);
    }

    @Transactional(readOnly = true)
    public DonorEligibilityResponse checkEligibility(User user) {
        DonorProfile profile = donorProfileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("DonorProfile", "userId", user.getId()));

        LocalDate today = LocalDate.now();
        List<String> reasons = new ArrayList<>();
        boolean eligible = true;
        LocalDate nextEligibleDate = today;

        // 1. Age check
        if (Period.between(profile.getDateOfBirth(), today).getYears() < MINIMUM_DONOR_AGE) {
            eligible = false;
            reasons.add("Donor must be at least 18 years of age to donate.");
        }

        // 2. Permanent deferral check
        if ("PERMANENTLY_DEFERRED".equalsIgnoreCase(profile.getEligibilityStatus())) {
            eligible = false;
            reasons.add("Donor is permanently deferred from blood donation due to clinical guidelines.");
            return new DonorEligibilityResponse(false, profile.getEligibilityStatus(), null, -1, reasons);
        }

        // 3. Temporary deferral check
        if ("TEMPORARILY_DEFERRED".equalsIgnoreCase(profile.getEligibilityStatus())) {
            if (profile.getDeferralEndDate() != null && profile.getDeferralEndDate().isAfter(today)) {
                eligible = false;
                reasons.add("Donor is temporarily deferred until " + profile.getDeferralEndDate() + ".");
                if (profile.getDeferralEndDate().isAfter(nextEligibleDate)) {
                    nextEligibleDate = profile.getDeferralEndDate();
                }
            }
        }

        // 4. Time interval from last donation check (56 days)
        if (profile.getLastDonationDate() != null) {
            LocalDate intervalDate = profile.getLastDonationDate().plusDays(MINIMUM_DONATION_INTERVAL_DAYS);
            if (intervalDate.isAfter(today)) {
                eligible = false;
                reasons.add("Minimum 56-day rest interval required between donations. Eligible again on " + intervalDate + ".");
                if (intervalDate.isAfter(nextEligibleDate)) {
                    nextEligibleDate = intervalDate;
                }
            }
        }

        long daysUntilEligible = eligible ? 0 : ChronoUnit.DAYS.between(today, nextEligibleDate);
        if (daysUntilEligible < 0) daysUntilEligible = 0;

        return new DonorEligibilityResponse(
                eligible,
                profile.getEligibilityStatus(),
                eligible ? today : nextEligibleDate,
                daysUntilEligible,
                reasons
        );
    }

    @Transactional(readOnly = true)
    public Page<DonorProfileResponse> getDonors(String search, String bloodGroup, String status, Pageable pageable) {
        String cleanSearch = (search != null && !search.isBlank()) ? search.trim() : null;
        String cleanBlood = (bloodGroup != null && !bloodGroup.isBlank()) ? bloodGroup.trim() : null;
        String cleanStatus = (status != null && !status.isBlank()) ? status.trim() : null;

        return donorProfileRepository.searchDonors(cleanSearch, cleanBlood, cleanStatus, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public DonorProfileResponse getDonorById(UUID donorId) {
        DonorProfile profile = donorProfileRepository.findById(donorId)
                .orElseThrow(() -> new ResourceNotFoundException("DonorProfile", "id", donorId));
        return mapToResponse(profile);
    }

    @Transactional
    public DonorProfileResponse updateDonorEligibility(UUID donorId, UpdateEligibilityRequest request, User admin) {
        DonorProfile profile = donorProfileRepository.findById(donorId)
                .orElseThrow(() -> new ResourceNotFoundException("DonorProfile", "id", donorId));

        profile.setEligibilityStatus(request.getStatus());
        profile.setDeferralEndDate(request.getDeferralEndDate());

        profile = donorProfileRepository.save(profile);
        return mapToResponse(profile);
    }

    private DonorProfileResponse mapToResponse(DonorProfile p) {
        DonorProfileResponse res = new DonorProfileResponse();
        res.setId(p.getId());
        res.setUserId(p.getUser().getId());
        res.setEmail(p.getUser().getEmail());
        res.setFirstName(p.getFirstName());
        res.setLastName(p.getLastName());
        res.setDateOfBirth(p.getDateOfBirth());
        res.setGender(p.getGender());
        res.setBloodGroup(p.getBloodGroup());
        res.setRhFactor(p.getRhFactor());
        res.setPhone(p.getPhone());
        res.setAddressLine1(p.getAddressLine1());
        res.setAddressLine2(p.getAddressLine2());
        res.setCity(p.getCity());
        res.setState(p.getState());
        res.setZipCode(p.getZipCode());
        res.setLastDonationDate(p.getLastDonationDate());
        res.setTotalDonations(p.getTotalDonations());
        res.setEligibilityStatus(p.getEligibilityStatus());
        res.setDeferralEndDate(p.getDeferralEndDate());

        if (p.getLastDonationDate() != null) {
            res.setNextEligibleDate(p.getLastDonationDate().plusDays(MINIMUM_DONATION_INTERVAL_DAYS));
        } else {
            res.setNextEligibleDate(LocalDate.now());
        }

        return res;
    }
}
