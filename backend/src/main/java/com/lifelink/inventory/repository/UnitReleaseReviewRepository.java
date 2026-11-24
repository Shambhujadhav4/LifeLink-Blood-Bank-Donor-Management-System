package com.lifelink.inventory.repository;

import com.lifelink.inventory.model.BloodUnit;
import com.lifelink.inventory.model.UnitReleaseReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UnitReleaseReviewRepository extends JpaRepository<UnitReleaseReview, UUID> {

    List<UnitReleaseReview> findByBloodUnitOrderByReviewDateDesc(BloodUnit bloodUnit);

    List<UnitReleaseReview> findByBloodUnitIdOrderByReviewDateDesc(UUID bloodUnitId);
}
