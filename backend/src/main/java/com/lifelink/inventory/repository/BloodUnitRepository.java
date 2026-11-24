package com.lifelink.inventory.repository;

import com.lifelink.inventory.model.BloodUnit;
import com.lifelink.inventory.model.BloodUnitStatus;
import com.lifelink.inventory.model.ComponentType;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BloodUnitRepository extends JpaRepository<BloodUnit, UUID> {

    @Query("SELECT u FROM BloodUnit u WHERE " +
           "(:status IS NULL OR u.status = :status) AND " +
           "(:bloodGroup IS NULL OR u.bloodGroup = :bloodGroup) AND " +
           "(:rhFactor IS NULL OR u.rhFactor = :rhFactor) AND " +
           "(:componentType IS NULL OR u.componentType = :componentType)")
    Page<BloodUnit> searchUnits(
            @Param("status") BloodUnitStatus status,
            @Param("bloodGroup") String bloodGroup,
            @Param("rhFactor") String rhFactor,
            @Param("componentType") ComponentType componentType,
            Pageable pageable
    );

    @Query("SELECT u.bloodGroup as bloodGroup, u.rhFactor as rhFactor, u.componentType as componentType, COUNT(u) as unitCount " +
           "FROM BloodUnit u WHERE u.status = :status " +
           "GROUP BY u.bloodGroup, u.rhFactor, u.componentType")
    List<StockAggregation> countUnitsByGroupAndComponent(@Param("status") BloodUnitStatus status);

    long countByStatus(BloodUnitStatus status);

    long countByStatusAndBloodGroupAndRhFactorAndComponentType(
            BloodUnitStatus status,
            String bloodGroup,
            String rhFactor,
            ComponentType componentType
    );

    List<BloodUnit> findByStatusAndBloodGroupAndRhFactorAndComponentType(
            BloodUnitStatus status,
            String bloodGroup,
            String rhFactor,
            ComponentType componentType
    );

    List<BloodUnit> findByStatusAndExpiryDateBefore(BloodUnitStatus status, LocalDate date);

    // CRITICAL PESSIMISTIC LOCKING QUERY FOR CONCURRENCY PRESERVATION (Stage 8)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM BloodUnit u WHERE u.id = :id")
    Optional<BloodUnit> findByIdForUpdate(@Param("id") UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM BloodUnit u WHERE u.status = 'AVAILABLE' AND u.bloodGroup = :bloodGroup AND u.rhFactor = :rhFactor AND u.componentType = :componentType ORDER BY u.expiryDate ASC")
    List<BloodUnit> findAvailableMatchingUnitsForUpdate(
            @Param("bloodGroup") String bloodGroup,
            @Param("rhFactor") String rhFactor,
            @Param("componentType") ComponentType componentType,
            Pageable pageable
    );

    interface StockAggregation {
        String getBloodGroup();
        String getRhFactor();
        ComponentType getComponentType();
        long getUnitCount();
    }
}
