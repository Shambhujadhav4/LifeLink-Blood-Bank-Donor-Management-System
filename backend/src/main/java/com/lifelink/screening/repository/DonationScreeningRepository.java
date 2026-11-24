package com.lifelink.screening.repository;

import com.lifelink.screening.model.DonationScreening;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DonationScreeningRepository extends JpaRepository<DonationScreening, UUID> {

    Optional<DonationScreening> findByAppointmentId(UUID appointmentId);

    boolean existsByAppointmentId(UUID appointmentId);
}
