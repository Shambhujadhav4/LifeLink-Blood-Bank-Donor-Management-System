package com.lifelink.appointment.service;

import com.lifelink.appointment.dto.AppointmentResponse;
import com.lifelink.appointment.dto.ConfirmAppointmentRequest;
import com.lifelink.appointment.dto.CreateAppointmentRequest;
import com.lifelink.appointment.model.Appointment;
import com.lifelink.appointment.model.AppointmentStatus;
import com.lifelink.appointment.repository.AppointmentRepository;
import com.lifelink.common.exception.BadRequestException;
import com.lifelink.common.exception.ConflictException;
import com.lifelink.common.exception.ForbiddenException;
import com.lifelink.common.exception.ResourceNotFoundException;
import com.lifelink.donor.dto.response.DonorEligibilityResponse;
import com.lifelink.donor.model.DonorProfile;
import com.lifelink.donor.repository.DonorProfileRepository;
import com.lifelink.donor.service.DonorService;
import com.lifelink.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DonorProfileRepository donorProfileRepository;
    private final DonorService donorService;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            DonorProfileRepository donorProfileRepository,
            DonorService donorService) {
        this.appointmentRepository = appointmentRepository;
        this.donorProfileRepository = donorProfileRepository;
        this.donorService = donorService;
    }

    @Transactional
    public AppointmentResponse requestAppointment(User donorUser, CreateAppointmentRequest request) {
        DonorProfile donor = donorProfileRepository.findByUser(donorUser)
                .orElseThrow(() -> new ResourceNotFoundException("DonorProfile", "userId", donorUser.getId()));

        // Check if donor is eligible
        DonorEligibilityResponse eligibility = donorService.checkEligibility(donorUser);
        if (!eligibility.isEligible()) {
            String reasons = String.join(" ", eligibility.getReasons());
            throw new BadRequestException("Cannot request appointment: " + reasons);
        }

        // Check if donor already has an active appointment (REQUESTED or CONFIRMED)
        AppointmentStatus[] activeStatuses = new AppointmentStatus[]{AppointmentStatus.REQUESTED, AppointmentStatus.CONFIRMED};
        if (appointmentRepository.existsByDonorAndStatusIn(donor, activeStatuses)) {
            throw new ConflictException("You already have an active appointment scheduled or awaiting confirmation.");
        }

        Appointment appointment = new Appointment(donor, request.getPreferredDate(), request.getPreferredTimeSlot());
        appointment = appointmentRepository.save(appointment);

        return mapToResponse(appointment);
    }

    @Transactional
    public AppointmentResponse cancelAppointmentByDonor(User donorUser, UUID appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", appointmentId));

        if (!appointment.getDonor().getUser().getId().equals(donorUser.getId())) {
            throw new ForbiddenException("You do not have permission to cancel this appointment.");
        }

        if (appointment.getStatus() != AppointmentStatus.REQUESTED && appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new BadRequestException("Only REQUESTED or CONFIRMED appointments can be cancelled.");
        }

        // Enforce 24-hour rule if confirmed
        LocalDate targetDate = appointment.getScheduledDate() != null ? appointment.getScheduledDate() : appointment.getPreferredDate();
        if (targetDate.isEqual(LocalDate.now()) || targetDate.isBefore(LocalDate.now())) {
            throw new BadRequestException("Appointments cannot be cancelled less than 24 hours prior to the scheduled date.");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setAdminNotes("Cancelled by donor.");
        appointment = appointmentRepository.save(appointment);

        return mapToResponse(appointment);
    }

    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getDonorAppointments(User donorUser, Pageable pageable) {
        DonorProfile donor = donorProfileRepository.findByUser(donorUser)
                .orElseThrow(() -> new ResourceNotFoundException("DonorProfile", "userId", donorUser.getId()));

        return appointmentRepository.findByDonorOrderByPreferredDateDesc(donor, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getAppointments(AppointmentStatus status, LocalDate date, Pageable pageable) {
        return appointmentRepository.searchAppointments(status, date, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getAppointmentById(UUID id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", id));
        return mapToResponse(appointment);
    }

    @Transactional
    public AppointmentResponse confirmAppointment(UUID appointmentId, ConfirmAppointmentRequest request, User admin) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", appointmentId));

        if (appointment.getStatus() != AppointmentStatus.REQUESTED) {
            throw new BadRequestException("Only appointments in REQUESTED status can be confirmed.");
        }

        appointment.setScheduledDate(request.getScheduledDate());
        appointment.setStatus(AppointmentStatus.CONFIRMED);
        if (request.getAdminNotes() != null && !request.getAdminNotes().isBlank()) {
            appointment.setAdminNotes(request.getAdminNotes());
        }

        appointment = appointmentRepository.save(appointment);
        return mapToResponse(appointment);
    }

    @Transactional
    public AppointmentResponse cancelAppointmentByAdmin(UUID appointmentId, String notes, User admin) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", appointmentId));

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new BadRequestException("Completed appointments cannot be cancelled.");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setAdminNotes(notes != null ? notes : "Cancelled by administrator.");

        appointment = appointmentRepository.save(appointment);
        return mapToResponse(appointment);
    }

    private AppointmentResponse mapToResponse(Appointment a) {
        AppointmentResponse res = new AppointmentResponse();
        res.setId(a.getId());
        res.setDonorId(a.getDonor().getId());
        res.setDonorName(a.getDonor().getFirstName() + " " + a.getDonor().getLastName());
        res.setDonorBloodGroup(a.getDonor().getBloodGroup() != null ? a.getDonor().getBloodGroup() + (a.getDonor().getRhFactor() != null ? a.getDonor().getRhFactor() : "") : "Unknown");
        res.setDonorPhone(a.getDonor().getPhone());
        res.setPreferredDate(a.getPreferredDate());
        res.setPreferredTimeSlot(a.getPreferredTimeSlot());
        res.setStatus(a.getStatus());
        res.setAdminNotes(a.getAdminNotes());
        res.setScheduledDate(a.getScheduledDate());
        res.setCreatedAt(a.getCreatedAt());
        return res;
    }
}
