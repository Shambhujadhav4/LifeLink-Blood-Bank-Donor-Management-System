package com.lifelink.request.repository;

import com.lifelink.inventory.model.BloodUnit;
import com.lifelink.request.model.BloodRequestItem;
import com.lifelink.request.model.BloodReservation;
import com.lifelink.request.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BloodReservationRepository extends JpaRepository<BloodReservation, UUID> {

    List<BloodReservation> findByRequestItem(BloodRequestItem requestItem);

    List<BloodReservation> findByBloodUnit(BloodUnit bloodUnit);

    List<BloodReservation> findByStatus(ReservationStatus status);

    boolean existsByBloodUnitAndStatus(BloodUnit bloodUnit, ReservationStatus status);

    Optional<BloodReservation> findByBloodUnitAndStatus(BloodUnit bloodUnit, ReservationStatus status);
}
