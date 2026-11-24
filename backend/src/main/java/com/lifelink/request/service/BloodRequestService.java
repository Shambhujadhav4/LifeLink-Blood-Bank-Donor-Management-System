package com.lifelink.request.service;

import com.lifelink.common.exception.BadRequestException;
import com.lifelink.common.exception.ForbiddenException;
import com.lifelink.common.exception.ResourceNotFoundException;
import com.lifelink.hospital.model.HospitalProfile;
import com.lifelink.hospital.repository.HospitalProfileRepository;
import com.lifelink.inventory.dto.BloodUnitResponse;
import com.lifelink.inventory.model.BloodUnit;
import com.lifelink.inventory.model.BloodUnitStatus;
import com.lifelink.inventory.repository.BloodUnitRepository;
import com.lifelink.request.dto.*;
import com.lifelink.request.model.*;
import com.lifelink.request.repository.BloodIssueRepository;
import com.lifelink.request.repository.BloodRequestItemRepository;
import com.lifelink.request.repository.BloodRequestRepository;
import com.lifelink.request.repository.BloodReservationRepository;
import com.lifelink.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class BloodRequestService {

    private final BloodRequestRepository bloodRequestRepository;
    private final BloodRequestItemRepository bloodRequestItemRepository;
    private final BloodReservationRepository bloodReservationRepository;
    private final BloodIssueRepository bloodIssueRepository;
    private final BloodUnitRepository bloodUnitRepository;
    private final HospitalProfileRepository hospitalProfileRepository;

    public BloodRequestService(
            BloodRequestRepository bloodRequestRepository,
            BloodRequestItemRepository bloodRequestItemRepository,
            BloodReservationRepository bloodReservationRepository,
            BloodIssueRepository bloodIssueRepository,
            BloodUnitRepository bloodUnitRepository,
            HospitalProfileRepository hospitalProfileRepository) {
        this.bloodRequestRepository = bloodRequestRepository;
        this.bloodRequestItemRepository = bloodRequestItemRepository;
        this.bloodReservationRepository = bloodReservationRepository;
        this.bloodIssueRepository = bloodIssueRepository;
        this.bloodUnitRepository = bloodUnitRepository;
        this.hospitalProfileRepository = hospitalProfileRepository;
    }

    @Transactional
    public BloodRequestResponse createRequest(CreateBloodRequest request, User hospitalUser) {
        HospitalProfile hospital = hospitalProfileRepository.findByUser(hospitalUser)
                .orElseThrow(() -> new ResourceNotFoundException("HospitalProfile", "userId", hospitalUser.getId()));

        if (!"VERIFIED".equalsIgnoreCase(hospital.getVerificationStatus())) {
            throw new ForbiddenException("Only verified hospital facilities can request blood. Current status: " + hospital.getVerificationStatus());
        }

        BloodRequest bloodRequest = new BloodRequest();
        bloodRequest.setHospital(hospital);
        bloodRequest.setUrgency(request.getUrgency());
        bloodRequest.setRequiredByDate(request.getRequiredByDate());
        bloodRequest.setStatus(BloodRequestStatus.PENDING);
        bloodRequest.setRequestDate(Instant.now());

        for (CreateBloodRequestItem itemDto : request.getItems()) {
            BloodRequestItem item = new BloodRequestItem();
            item.setBloodGroup(itemDto.getBloodGroup());
            item.setRhFactor(itemDto.getRhFactor());
            item.setComponentType(itemDto.getComponentType());
            item.setQuantityRequested(itemDto.getQuantityRequested());
            item.setNotes(itemDto.getNotes());
            bloodRequest.addItem(item);
        }

        bloodRequest = bloodRequestRepository.save(bloodRequest);
        return mapToResponse(bloodRequest);
    }

    @Transactional
    public BloodRequestResponse cancelRequest(UUID requestId, User hospitalUser) {
        BloodRequest bloodRequest = bloodRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("BloodRequest", "id", requestId));

        if (!bloodRequest.getHospital().getUser().getId().equals(hospitalUser.getId())) {
            throw new ForbiddenException("You can only cancel blood requests submitted by your hospital facility.");
        }

        if (bloodRequest.getStatus() != BloodRequestStatus.PENDING) {
            throw new BadRequestException("Only blood requests in PENDING status can be cancelled. Current status: " + bloodRequest.getStatus());
        }

        bloodRequest.setStatus(BloodRequestStatus.CANCELLED);
        bloodRequest = bloodRequestRepository.save(bloodRequest);
        return mapToResponse(bloodRequest);
    }

    @Transactional
    public BloodRequestResponse approveRequest(UUID requestId, String adminNotes, User admin) {
        BloodRequest bloodRequest = bloodRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("BloodRequest", "id", requestId));

        if (bloodRequest.getStatus() != BloodRequestStatus.PENDING && bloodRequest.getStatus() != BloodRequestStatus.PARTIALLY_APPROVED) {
            throw new BadRequestException("Request cannot be approved from status: " + bloodRequest.getStatus());
        }

        bloodRequest.setStatus(BloodRequestStatus.APPROVED);
        bloodRequest.setAdminNotes(adminNotes);
        bloodRequest.setReviewedBy(admin);
        bloodRequest.setReviewedAt(Instant.now());

        bloodRequest = bloodRequestRepository.save(bloodRequest);
        return mapToResponse(bloodRequest);
    }

    @Transactional
    public BloodRequestResponse rejectRequest(UUID requestId, RejectBloodRequest rejectDto, User admin) {
        BloodRequest bloodRequest = bloodRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("BloodRequest", "id", requestId));

        if (bloodRequest.getStatus() != BloodRequestStatus.PENDING) {
            throw new BadRequestException("Only PENDING requests can be rejected. Current status: " + bloodRequest.getStatus());
        }

        bloodRequest.setStatus(BloodRequestStatus.REJECTED);
        bloodRequest.setAdminNotes(rejectDto.getReason());
        bloodRequest.setReviewedBy(admin);
        bloodRequest.setReviewedAt(Instant.now());

        bloodRequest = bloodRequestRepository.save(bloodRequest);
        return mapToResponse(bloodRequest);
    }

    @Transactional
    public BloodRequestItemResponse reserveUnitsForItem(UUID itemId, ReserveUnitsRequest reserveDto, User admin) {
        BloodRequestItem item = bloodRequestItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("BloodRequestItem", "id", itemId));

        BloodRequest request = item.getRequest();
        if (request.getStatus() == BloodRequestStatus.REJECTED || request.getStatus() == BloodRequestStatus.CANCELLED) {
            throw new BadRequestException("Cannot reserve units for a " + request.getStatus() + " blood request.");
        }

        // Count current active reservations for this item
        List<BloodReservation> existingReservations = bloodReservationRepository.findByRequestItem(item);
        long activeReservationCount = existingReservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.ACTIVE)
                .count();

        int remainingNeeded = item.getQuantityRequested() - item.getQuantityFulfilled() - (int) activeReservationCount;
        if (remainingNeeded <= 0) {
            throw new BadRequestException("All requested units for this line item are already fulfilled or actively reserved.");
        }

        int toReserve = remainingNeeded;
        if (reserveDto != null && reserveDto.getUnitsToReserve() != null && reserveDto.getUnitsToReserve() > 0) {
            toReserve = Math.min(remainingNeeded, reserveDto.getUnitsToReserve());
        }

        List<BloodUnit> unitsToLock = new ArrayList<>();

        if (reserveDto != null && reserveDto.getSpecificUnitIds() != null && !reserveDto.getSpecificUnitIds().isEmpty()) {
            for (UUID unitId : reserveDto.getSpecificUnitIds()) {
                BloodUnit unit = bloodUnitRepository.findByIdForUpdate(unitId)
                        .orElseThrow(() -> new ResourceNotFoundException("BloodUnit", "id", unitId));

                if (unit.getStatus() != BloodUnitStatus.AVAILABLE) {
                    throw new BadRequestException("Unit " + unitId + " is not AVAILABLE (Status: " + unit.getStatus() + ")");
                }
                if (!unit.getBloodGroup().equals(item.getBloodGroup()) ||
                    !unit.getRhFactor().equals(item.getRhFactor()) ||
                    unit.getComponentType() != item.getComponentType()) {
                    throw new BadRequestException("Unit " + unitId + " attributes do not match requested item.");
                }
                unitsToLock.add(unit);
            }
        } else {
            // FEFO: Fetch available matching units with pessimistic lock
            List<BloodUnit> matchingUnits = bloodUnitRepository.findAvailableMatchingUnitsForUpdate(
                    item.getBloodGroup(),
                    item.getRhFactor(),
                    item.getComponentType(),
                    PageRequest.of(0, toReserve)
            );

            if (matchingUnits.isEmpty()) {
                throw new BadRequestException("Insufficient inventory: No AVAILABLE " + item.getBloodGroup() + " " + item.getRhFactor() + " " + item.getComponentType() + " units in stock.");
            }
            unitsToLock.addAll(matchingUnits);
        }

        for (BloodUnit unit : unitsToLock) {
            unit.setStatus(BloodUnitStatus.RESERVED);
            bloodUnitRepository.save(unit);

            BloodReservation reservation = new BloodReservation(item, unit, admin);
            bloodReservationRepository.save(reservation);
        }

        // Update item quantityApproved
        int totalApproved = (int) (activeReservationCount + unitsToLock.size() + item.getQuantityFulfilled());
        item.setQuantityApproved(totalApproved);
        item = bloodRequestItemRepository.save(item);

        // Update request status if PENDING
        if (request.getStatus() == BloodRequestStatus.PENDING) {
            request.setStatus(BloodRequestStatus.PARTIALLY_APPROVED);
            bloodRequestRepository.save(request);
        }

        return mapToItemResponse(item);
    }

    @Transactional
    public BloodIssueResponse issueReservedUnit(UUID reservationId, IssueBloodUnitRequest issueDto, User admin) {
        BloodReservation reservation = bloodReservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("BloodReservation", "id", reservationId));

        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new BadRequestException("Cannot issue blood unit: Reservation is not ACTIVE (Status: " + reservation.getStatus() + ")");
        }

        BloodUnit unit = reservation.getBloodUnit();
        if (unit.getStatus() != BloodUnitStatus.RESERVED) {
            throw new BadRequestException("Blood unit status conflict: Expected RESERVED but found " + unit.getStatus());
        }

        // 1. Transition reservation & unit
        reservation.setStatus(ReservationStatus.ISSUED);
        bloodReservationRepository.save(reservation);

        unit.setStatus(BloodUnitStatus.ISSUED);
        bloodUnitRepository.save(unit);

        // 2. Create blood issue record
        BloodIssue issue = new BloodIssue(reservation, admin, issueDto.getRecipientReference(), issueDto.getClinicalNotes());
        issue = bloodIssueRepository.save(issue);

        // 3. Update quantity fulfilled on request item
        BloodRequestItem item = reservation.getRequestItem();
        item.setQuantityFulfilled(item.getQuantityFulfilled() + 1);
        bloodRequestItemRepository.save(item);

        // 4. Check if whole request is fulfilled
        BloodRequest request = item.getRequest();
        boolean allItemsFulfilled = request.getItems().stream()
                .allMatch(i -> i.getQuantityFulfilled() >= i.getQuantityRequested());

        if (allItemsFulfilled) {
            request.setStatus(BloodRequestStatus.FULFILLED);
            bloodRequestRepository.save(request);
        }

        return mapToIssueResponse(issue);
    }

    @Transactional
    public BloodReservationResponse cancelReservation(UUID reservationId, CancelReservationRequest cancelDto, User admin) {
        BloodReservation reservation = bloodReservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("BloodReservation", "id", reservationId));

        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new BadRequestException("Only ACTIVE reservations can be cancelled. Current status: " + reservation.getStatus());
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setCancelledAt(Instant.now());
        reservation.setCancellationReason(cancelDto.getReason());
        reservation = bloodReservationRepository.save(reservation);

        // Release blood unit back to AVAILABLE
        BloodUnit unit = reservation.getBloodUnit();
        if (unit.getStatus() == BloodUnitStatus.RESERVED) {
            unit.setStatus(BloodUnitStatus.AVAILABLE);
            bloodUnitRepository.save(unit);
        }

        return mapToReservationResponse(reservation);
    }

    @Transactional(readOnly = true)
    public Page<BloodRequestResponse> getHospitalRequests(User hospitalUser, BloodRequestStatus status, Pageable pageable) {
        HospitalProfile hospital = hospitalProfileRepository.findByUser(hospitalUser)
                .orElseThrow(() -> new ResourceNotFoundException("HospitalProfile", "userId", hospitalUser.getId()));

        if (status != null) {
            return bloodRequestRepository.findByHospitalAndStatusOrderByRequestDateDesc(hospital, status, pageable)
                    .map(this::mapToResponse);
        }
        return bloodRequestRepository.findByHospitalOrderByRequestDateDesc(hospital, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public BloodRequestResponse getHospitalRequestById(UUID id, User hospitalUser) {
        BloodRequest bloodRequest = bloodRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BloodRequest", "id", id));

        if (!bloodRequest.getHospital().getUser().getId().equals(hospitalUser.getId())) {
            throw new ForbiddenException("Access denied to blood requests owned by other hospital facilities.");
        }

        return mapToResponse(bloodRequest);
    }

    @Transactional(readOnly = true)
    public Page<BloodRequestResponse> searchRequests(UUID hospitalId, BloodRequestStatus status, RequestUrgency urgency, Pageable pageable) {
        HospitalProfile hospital = null;
        if (hospitalId != null) {
            hospital = hospitalProfileRepository.findById(hospitalId).orElse(null);
        }

        return bloodRequestRepository.searchRequests(hospital, status, urgency, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public BloodRequestResponse getRequestById(UUID id) {
        BloodRequest bloodRequest = bloodRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BloodRequest", "id", id));
        return mapToResponse(bloodRequest);
    }

    private BloodRequestResponse mapToResponse(BloodRequest r) {
        BloodRequestResponse res = new BloodRequestResponse();
        res.setId(r.getId());
        res.setHospitalId(r.getHospital().getId());
        res.setHospitalName(r.getHospital().getHospitalName());
        res.setHospitalLicenseNumber(r.getHospital().getLicenseNumber());
        res.setHospitalCity(r.getHospital().getCity());
        res.setRequestDate(r.getRequestDate());
        res.setUrgency(r.getUrgency());
        res.setRequiredByDate(r.getRequiredByDate());
        res.setStatus(r.getStatus());
        res.setAdminNotes(r.getAdminNotes());

        if (r.getReviewedBy() != null) {
            res.setReviewedById(r.getReviewedBy().getId());
            res.setReviewedByName(r.getReviewedBy().getEmail());
            res.setReviewedAt(r.getReviewedAt());
        }

        if (r.getItems() != null) {
            res.setItems(r.getItems().stream().map(this::mapToItemResponse).toList());
        }

        return res;
    }

    private BloodRequestItemResponse mapToItemResponse(BloodRequestItem i) {
        BloodRequestItemResponse res = new BloodRequestItemResponse();
        res.setId(i.getId());
        res.setBloodGroup(i.getBloodGroup());
        res.setRhFactor(i.getRhFactor());
        res.setComponentType(i.getComponentType());
        res.setQuantityRequested(i.getQuantityRequested());
        res.setQuantityApproved(i.getQuantityApproved());
        res.setQuantityFulfilled(i.getQuantityFulfilled());
        res.setNotes(i.getNotes());

        List<BloodReservation> reservations = bloodReservationRepository.findByRequestItem(i);
        if (reservations != null) {
            res.setReservations(reservations.stream().map(this::mapToReservationResponse).toList());
        }

        return res;
    }

    private BloodReservationResponse mapToReservationResponse(BloodReservation res) {
        BloodReservationResponse dto = new BloodReservationResponse();
        dto.setId(res.getId());
        dto.setRequestItemId(res.getRequestItem().getId());
        dto.setBloodUnitId(res.getBloodUnit().getId());
        dto.setBloodUnit(mapUnitToResponse(res.getBloodUnit()));
        dto.setReservedById(res.getReservedBy().getId());
        dto.setReservedByName(res.getReservedBy().getEmail());
        dto.setReservedAt(res.getReservedAt());
        dto.setStatus(res.getStatus());
        dto.setCancelledAt(res.getCancelledAt());
        dto.setCancellationReason(res.getCancellationReason());
        return dto;
    }

    private BloodIssueResponse mapToIssueResponse(BloodIssue issue) {
        BloodIssueResponse dto = new BloodIssueResponse();
        dto.setId(issue.getId());
        dto.setReservationId(issue.getReservation().getId());
        dto.setIssuedById(issue.getIssuedBy().getId());
        dto.setIssuedByName(issue.getIssuedBy().getEmail());
        dto.setIssuedAt(issue.getIssuedAt());
        dto.setRecipientReference(issue.getRecipientReference());
        dto.setClinicalNotes(issue.getClinicalNotes());
        return dto;
    }

    private BloodUnitResponse mapUnitToResponse(BloodUnit u) {
        BloodUnitResponse res = new BloodUnitResponse();
        res.setId(u.getId());
        res.setDonationId(u.getDonation().getId());
        res.setComponentType(u.getComponentType());
        res.setBloodGroup(u.getBloodGroup());
        res.setRhFactor(u.getRhFactor());
        res.setVolumeMl(u.getVolumeMl());
        res.setCollectionDate(u.getCollectionDate());
        res.setExpiryDate(u.getExpiryDate());
        res.setStorageLocation(u.getStorageLocation());
        res.setStatus(u.getStatus());
        res.setExpired(u.isExpired());
        return res;
    }
}
