package com.lifelink.hospital.service;

import com.lifelink.common.exception.BadRequestException;
import com.lifelink.common.exception.ResourceNotFoundException;
import com.lifelink.hospital.dto.request.RejectHospitalRequest;
import com.lifelink.hospital.dto.request.UpdateHospitalProfileRequest;
import com.lifelink.hospital.dto.response.HospitalProfileResponse;
import com.lifelink.hospital.model.HospitalProfile;
import com.lifelink.hospital.repository.HospitalProfileRepository;
import com.lifelink.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class HospitalService {

    private final HospitalProfileRepository hospitalProfileRepository;

    public HospitalService(HospitalProfileRepository hospitalProfileRepository) {
        this.hospitalProfileRepository = hospitalProfileRepository;
    }

    @Transactional(readOnly = true)
    public HospitalProfileResponse getHospitalProfile(User user) {
        HospitalProfile profile = hospitalProfileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("HospitalProfile", "userId", user.getId()));
        return mapToResponse(profile);
    }

    @Transactional
    public HospitalProfileResponse updateHospitalProfile(User user, UpdateHospitalProfileRequest request) {
        HospitalProfile profile = hospitalProfileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("HospitalProfile", "userId", user.getId()));

        profile.setHospitalName(request.getHospitalName());
        profile.setPhone(request.getPhone());
        profile.setContactEmail(request.getContactEmail());
        profile.setAddressLine1(request.getAddressLine1());
        profile.setAddressLine2(request.getAddressLine2());
        profile.setCity(request.getCity());
        profile.setState(request.getState());
        profile.setZipCode(request.getZipCode());

        profile = hospitalProfileRepository.save(profile);
        return mapToResponse(profile);
    }

    @Transactional(readOnly = true)
    public Page<HospitalProfileResponse> getHospitals(String status, String search, Pageable pageable) {
        String cleanStatus = (status != null && !status.isBlank()) ? status.trim() : null;
        String cleanSearch = (search != null && !search.isBlank()) ? search.trim() : null;

        return hospitalProfileRepository.searchHospitals(cleanSearch, cleanStatus, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public HospitalProfileResponse getHospitalById(UUID hospitalId) {
        HospitalProfile profile = hospitalProfileRepository.findById(hospitalId)
                .orElseThrow(() -> new ResourceNotFoundException("HospitalProfile", "id", hospitalId));
        return mapToResponse(profile);
    }

    @Transactional
    public HospitalProfileResponse verifyHospital(UUID hospitalId, User admin) {
        HospitalProfile profile = hospitalProfileRepository.findById(hospitalId)
                .orElseThrow(() -> new ResourceNotFoundException("HospitalProfile", "id", hospitalId));

        if ("VERIFIED".equalsIgnoreCase(profile.getVerificationStatus())) {
            throw new BadRequestException("Hospital is already verified.");
        }

        profile.setVerificationStatus("VERIFIED");
        profile.setVerifiedBy(admin.getId());
        profile.setVerifiedAt(Instant.now());
        profile.setRejectionReason(null);

        profile = hospitalProfileRepository.save(profile);
        return mapToResponse(profile);
    }

    @Transactional
    public HospitalProfileResponse rejectHospital(UUID hospitalId, RejectHospitalRequest request, User admin) {
        HospitalProfile profile = hospitalProfileRepository.findById(hospitalId)
                .orElseThrow(() -> new ResourceNotFoundException("HospitalProfile", "id", hospitalId));

        profile.setVerificationStatus("REJECTED");
        profile.setVerifiedBy(admin.getId());
        profile.setVerifiedAt(Instant.now());
        profile.setRejectionReason(request.getReason());

        profile = hospitalProfileRepository.save(profile);
        return mapToResponse(profile);
    }

    @Transactional(readOnly = true)
    public boolean isHospitalVerified(UUID userId) {
        return hospitalProfileRepository.findByUserId(userId)
                .map(p -> "VERIFIED".equalsIgnoreCase(p.getVerificationStatus()))
                .orElse(false);
    }

    private HospitalProfileResponse mapToResponse(HospitalProfile h) {
        HospitalProfileResponse res = new HospitalProfileResponse();
        res.setId(h.getId());
        res.setUserId(h.getUser().getId());
        res.setEmail(h.getUser().getEmail());
        res.setHospitalName(h.getHospitalName());
        res.setLicenseNumber(h.getLicenseNumber());
        res.setPhone(h.getPhone());
        res.setContactEmail(h.getContactEmail());
        res.setAddressLine1(h.getAddressLine1());
        res.setAddressLine2(h.getAddressLine2());
        res.setCity(h.getCity());
        res.setState(h.getState());
        res.setZipCode(h.getZipCode());
        res.setVerificationStatus(h.getVerificationStatus());
        res.setVerifiedBy(h.getVerifiedBy());
        res.setVerifiedAt(h.getVerifiedAt());
        res.setRejectionReason(h.getRejectionReason());
        return res;
    }
}
