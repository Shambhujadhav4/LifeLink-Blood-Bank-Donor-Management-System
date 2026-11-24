package com.lifelink.inventory.repository;

import com.lifelink.inventory.model.ComponentType;
import com.lifelink.inventory.model.StockThreshold;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface StockThresholdRepository extends JpaRepository<StockThreshold, UUID> {

    Optional<StockThreshold> findByBloodGroupAndRhFactorAndComponentType(
            String bloodGroup,
            String rhFactor,
            ComponentType componentType
    );
}
