package com.lifelink.appointment.repository;

import com.lifelink.appointment.model.Appointment;
import com.lifelink.appointment.model.AppointmentStatus;
import com.lifelink.donor.model.DonorProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.UUID;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    Page<Appointment> findByDonorOrderByPreferredDateDesc(DonorProfile donor, Pageable pageable);

    @Query("SELECT a FROM Appointment a WHERE " +
           "(:status IS NULL OR a.status = :status) AND " +
           "(:date IS NULL OR a.preferredDate = :date OR a.scheduledDate = :date)")
    Page<Appointment> searchAppointments(
            @Param("status") AppointmentStatus status,
            @Param("date") LocalDate date,
            Pageable pageable
    );

    boolean existsByDonorAndStatusIn(DonorProfile donor, AppointmentStatus[] statuses);

    long countByDonor(DonorProfile donor);

    java.util.List<Appointment> findByDonor(DonorProfile donor);
}
