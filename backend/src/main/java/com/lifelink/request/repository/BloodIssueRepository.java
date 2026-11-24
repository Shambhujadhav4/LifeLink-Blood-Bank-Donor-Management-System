package com.lifelink.request.repository;

import com.lifelink.request.model.BloodIssue;
import com.lifelink.request.model.BloodReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface BloodIssueRepository extends JpaRepository<BloodIssue, UUID> {

    Optional<BloodIssue> findByReservation(BloodReservation reservation);

    Optional<BloodIssue> findByReservationId(UUID reservationId);
}
