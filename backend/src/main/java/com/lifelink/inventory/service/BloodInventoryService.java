package com.lifelink.inventory.service;

import com.lifelink.common.exception.BadRequestException;
import com.lifelink.common.exception.ResourceNotFoundException;
import com.lifelink.donation.model.Donation;
import com.lifelink.inventory.dto.*;
import com.lifelink.inventory.model.*;
import com.lifelink.inventory.repository.BloodUnitRepository;
import com.lifelink.inventory.repository.StockThresholdRepository;
import com.lifelink.inventory.repository.UnitReleaseReviewRepository;
import com.lifelink.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class BloodInventoryService {

    private final BloodUnitRepository bloodUnitRepository;
    private final UnitReleaseReviewRepository releaseReviewRepository;
    private final StockThresholdRepository stockThresholdRepository;

    public BloodInventoryService(
            BloodUnitRepository bloodUnitRepository,
            UnitReleaseReviewRepository releaseReviewRepository,
            StockThresholdRepository stockThresholdRepository) {
        this.bloodUnitRepository = bloodUnitRepository;
        this.releaseReviewRepository = releaseReviewRepository;
        this.stockThresholdRepository = stockThresholdRepository;
    }

    @Transactional
    public List<BloodUnitResponse> createInitialUnitsForDonation(Donation donation, String storageLocation) {
        String location = (storageLocation != null && !storageLocation.isBlank()) ? storageLocation : "Quarantine-Storage-A1";
        String bloodGroup = donation.getDonor().getBloodGroup() != null ? donation.getDonor().getBloodGroup() : "O";
        String rhFactor = donation.getDonor().getRhFactor() != null ? donation.getDonor().getRhFactor() : "POSITIVE";
        LocalDate collectionDate = LocalDate.now();

        List<BloodUnit> unitsToCreate = new ArrayList<>();

        switch (donation.getDonationType()) {
            case PLATELETS -> unitsToCreate.add(new BloodUnit(donation, ComponentType.PLATELETS, bloodGroup, rhFactor, 50, collectionDate, location));
            case PLASMA -> unitsToCreate.add(new BloodUnit(donation, ComponentType.PLASMA, bloodGroup, rhFactor, 250, collectionDate, location));
            case DOUBLE_RED_CELLS -> {
                unitsToCreate.add(new BloodUnit(donation, ComponentType.RED_BLOOD_CELLS, bloodGroup, rhFactor, 300, collectionDate, location));
                unitsToCreate.add(new BloodUnit(donation, ComponentType.RED_BLOOD_CELLS, bloodGroup, rhFactor, 300, collectionDate, location));
            }
            case WHOLE_BLOOD -> unitsToCreate.add(new BloodUnit(donation, ComponentType.WHOLE_BLOOD, bloodGroup, rhFactor, donation.getVolumeMl(), collectionDate, location));
            default -> unitsToCreate.add(new BloodUnit(donation, ComponentType.WHOLE_BLOOD, bloodGroup, rhFactor, donation.getVolumeMl(), collectionDate, location));
        }

        List<BloodUnit> saved = bloodUnitRepository.saveAll(unitsToCreate);
        return saved.stream().map(this::mapToResponse).toList();
    }

    @Transactional
    public List<BloodUnitResponse> fractionateWholeBlood(Donation donation, List<ComponentType> components, String storageLocation) {
        String location = (storageLocation != null && !storageLocation.isBlank()) ? storageLocation : "Quarantine-Storage-A1";
        String bloodGroup = donation.getDonor().getBloodGroup() != null ? donation.getDonor().getBloodGroup() : "O";
        String rhFactor = donation.getDonor().getRhFactor() != null ? donation.getDonor().getRhFactor() : "POSITIVE";
        LocalDate collectionDate = LocalDate.now();

        List<BloodUnit> unitsToCreate = new ArrayList<>();
        for (ComponentType component : components) {
            unitsToCreate.add(new BloodUnit(
                    donation,
                    component,
                    bloodGroup,
                    rhFactor,
                    component.getDefaultVolumeMl(),
                    collectionDate,
                    location
            ));
        }

        List<BloodUnit> saved = bloodUnitRepository.saveAll(unitsToCreate);
        return saved.stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public Page<BloodUnitResponse> searchUnits(
            BloodUnitStatus status,
            String bloodGroup,
            String rhFactor,
            ComponentType componentType,
            Pageable pageable) {

        return bloodUnitRepository.searchUnits(status, bloodGroup, rhFactor, componentType, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public BloodUnitResponse getUnitById(UUID id) {
        BloodUnit unit = bloodUnitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BloodUnit", "id", id));
        return mapToResponse(unit);
    }

    @Transactional
    public BloodUnitResponse recordReleaseReview(RecordReleaseReviewRequest request, User staff) {
        BloodUnit unit = bloodUnitRepository.findById(request.getBloodUnitId())
                .orElseThrow(() -> new ResourceNotFoundException("BloodUnit", "id", request.getBloodUnitId()));

        if (unit.getStatus() != BloodUnitStatus.QUARANTINED) {
            throw new BadRequestException("Only blood units in QUARANTINED status can undergo clinical release review. Current status: " + unit.getStatus());
        }

        UnitReleaseReview review = new UnitReleaseReview(unit, staff, request.getDecision(), request.getReason());
        releaseReviewRepository.save(review);

        // Execute state transition
        switch (request.getDecision()) {
            case RELEASE -> unit.setStatus(BloodUnitStatus.AVAILABLE);
            case REJECT -> unit.setStatus(BloodUnitStatus.DISCARDED);
            case HOLD -> {
                // Unit remains QUARANTINED
            }
        }

        unit = bloodUnitRepository.save(unit);
        return mapToResponse(unit);
    }

    @Transactional
    public BloodUnitResponse discardUnit(UUID id, DiscardUnitRequest request, User staff) {
        BloodUnit unit = bloodUnitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BloodUnit", "id", id));

        if (unit.getStatus() == BloodUnitStatus.ISSUED) {
            throw new BadRequestException("Issued blood units cannot be discarded.");
        }
        if (unit.getStatus() == BloodUnitStatus.DISCARDED) {
            throw new BadRequestException("Unit is already discarded.");
        }

        unit.setStatus(BloodUnitStatus.DISCARDED);
        unit = bloodUnitRepository.save(unit);

        UnitReleaseReview review = new UnitReleaseReview(unit, staff, ReleaseDecision.REJECT, "Manual Discard: " + request.getReason());
        releaseReviewRepository.save(review);

        return mapToResponse(unit);
    }

    @Transactional(readOnly = true)
    public List<InventorySummaryResponse> getInventorySummary() {
        String[] bloodGroups = {"A", "B", "AB", "O"};
        String[] rhFactors = {"POSITIVE", "NEGATIVE"};
        ComponentType[] components = ComponentType.values();

        // Fetch counts for AVAILABLE, QUARANTINED, RESERVED
        Map<String, Long> availableMap = buildCountMap(bloodUnitRepository.countUnitsByGroupAndComponent(BloodUnitStatus.AVAILABLE));
        Map<String, Long> quarantinedMap = buildCountMap(bloodUnitRepository.countUnitsByGroupAndComponent(BloodUnitStatus.QUARANTINED));
        Map<String, Long> reservedMap = buildCountMap(bloodUnitRepository.countUnitsByGroupAndComponent(BloodUnitStatus.RESERVED));

        List<InventorySummaryResponse> summaryList = new ArrayList<>();

        for (String bg : bloodGroups) {
            for (String rh : rhFactors) {
                for (ComponentType comp : components) {
                    String key = bg + "_" + rh + "_" + comp.name();
                    long available = availableMap.getOrDefault(key, 0L);
                    long quarantined = quarantinedMap.getOrDefault(key, 0L);
                    long reserved = reservedMap.getOrDefault(key, 0L);

                    int threshold = stockThresholdRepository
                            .findByBloodGroupAndRhFactorAndComponentType(bg, rh, comp)
                            .map(StockThreshold::getMinimumUnits)
                            .orElse(5);

                    summaryList.add(new InventorySummaryResponse(bg, rh, comp, available, quarantined, reserved, threshold));
                }
            }
        }

        return summaryList;
    }

    @Transactional(readOnly = true)
    public List<StockThresholdResponse> getStockThresholds() {
        return stockThresholdRepository.findAll().stream()
                .map(t -> new StockThresholdResponse(t.getId(), t.getBloodGroup(), t.getRhFactor(), t.getComponentType(), t.getMinimumUnits()))
                .toList();
    }

    @Transactional
    public StockThresholdResponse updateStockThreshold(StockThresholdRequest request) {
        StockThreshold threshold = stockThresholdRepository
                .findByBloodGroupAndRhFactorAndComponentType(request.getBloodGroup(), request.getRhFactor(), request.getComponentType())
                .orElse(new StockThreshold(request.getBloodGroup(), request.getRhFactor(), request.getComponentType(), request.getMinimumUnits()));

        threshold.setMinimumUnits(request.getMinimumUnits());
        threshold = stockThresholdRepository.save(threshold);

        return new StockThresholdResponse(threshold.getId(), threshold.getBloodGroup(), threshold.getRhFactor(), threshold.getComponentType(), threshold.getMinimumUnits());
    }

    private Map<String, Long> buildCountMap(List<BloodUnitRepository.StockAggregation> aggregations) {
        Map<String, Long> map = new HashMap<>();
        for (BloodUnitRepository.StockAggregation agg : aggregations) {
            String key = agg.getBloodGroup() + "_" + agg.getRhFactor() + "_" + agg.getComponentType().name();
            map.put(key, agg.getUnitCount());
        }
        return map;
    }

    private BloodUnitResponse mapToResponse(BloodUnit u) {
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
