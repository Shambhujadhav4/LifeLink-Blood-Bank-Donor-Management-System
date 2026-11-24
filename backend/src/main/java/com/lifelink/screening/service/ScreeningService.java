package com.lifelink.screening.service;

import com.lifelink.appointment.model.Appointment;
import com.lifelink.appointment.model.AppointmentStatus;
import com.lifelink.appointment.repository.AppointmentRepository;
import com.lifelink.common.exception.BadRequestException;
import com.lifelink.common.exception.ConflictException;
import com.lifelink.common.exception.ResourceNotFoundException;
import com.lifelink.donor.model.DonorProfile;
import com.lifelink.donor.repository.DonorProfileRepository;
import com.lifelink.screening.dto.RecordScreeningRequest;
import com.lifelink.screening.dto.ScreeningResponse;
import com.lifelink.screening.model.DonationScreening;
import com.lifelink.screening.model.ScreeningOutcome;
import com.lifelink.screening.repository.DonationScreeningRepository;
import com.lifelink.user.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class ScreeningService {

    private final DonationScreeningRepository screeningRepository;
    private final AppointmentRepository appointmentRepository;
    private final DonorProfileRepository donorProfileRepository;

    public ScreeningService(
            DonationScreeningRepository screeningRepository,
            AppointmentRepository appointmentRepository,
            DonorProfileRepository donorProfileRepository) {
        this.screeningRepository = screeningRepository;
        this.appointmentRepository = appointmentRepository;
        this.donorProfileRepository = donorProfileRepository;
    }

    @Transactional
    public ScreeningResponse recordScreening(RecordScreeningRequest request, User staff) {
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", request.getAppointmentId()));

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED && appointment.getStatus() != AppointmentStatus.REQUESTED) {
            throw new BadRequestException("Screening can only be conducted for an appointment in CONFIRMED or REQUESTED status.");
        }

        if (screeningRepository.existsByAppointmentId(appointment.getId())) {
            throw new ConflictException("A medical screening record already exists for this appointment.");
        }

        DonorProfile donor = appointment.getDonor();

        DonationScreening screening = new DonationScreening();
        screening.setAppointment(appointment);
        screening.setDonor(donor);
        screening.setScreenedBy(staff);
        screening.setHemoglobinLevel(request.getHemoglobinLevel());
        screening.setBloodPressureSystolic(request.getBloodPressureSystolic());
        screening.setBloodPressureDiastolic(request.getBloodPressureDiastolic());
        screening.setPulseRate(request.getPulseRate());
        screening.setWeightKg(request.getWeightKg());
        screening.setTemperatureCelsius(request.getTemperatureCelsius());
        screening.setScreeningOutcome(request.getScreeningOutcome());
        screening.setDeferralReason(request.getDeferralReason());
        screening.setNotes(request.getNotes());

        screening = screeningRepository.save(screening);

        // Transition appointment to COMPLETED
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);

        // Adjust donor eligibility if outcome is DEFERRED
        if (request.getScreeningOutcome() == ScreeningOutcome.DEFERRED) {
            donor.setEligibilityStatus("TEMPORARILY_DEFERRED");
            donor.setDeferralEndDate(LocalDate.now().plusDays(30)); // 30-day default deferral
            donorProfileRepository.save(donor);
        }

        return mapToResponse(screening);
    }

    @Transactional(readOnly = true)
    public ScreeningResponse getScreeningByAppointmentId(UUID appointmentId) {
        DonationScreening screening = screeningRepository.findByAppointmentId(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("DonationScreening", "appointmentId", appointmentId));
        return mapToResponse(screening);
    }

    @Transactional(readOnly = true)
    public ScreeningResponse getScreeningById(UUID id) {
        DonationScreening screening = screeningRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DonationScreening", "id", id));
        return mapToResponse(screening);
    }

    private ScreeningResponse mapToResponse(DonationScreening s) {
        ScreeningResponse res = new ScreeningResponse();
        res.setId(s.getId());
        res.setAppointmentId(s.getAppointment().getId());
        res.setDonorId(s.getDonor().getId());
        res.setDonorName(s.getDonor().getFirstName() + " " + s.getDonor().getLastName());
        res.setScreenedById(s.getScreenedBy().getId());
        res.setScreenedByName(s.getScreenedBy().getEmail());
        res.setScreeningDate(s.getScreeningDate());
        res.setHemoglobinLevel(s.getHemoglobinLevel());
        res.setBloodPressureSystolic(s.getBloodPressureSystolic());
        res.setBloodPressureDiastolic(s.getBloodPressureDiastolic());
        res.setPulseRate(s.getPulseRate());
        res.setWeightKg(s.getWeightKg());
        res.setTemperatureCelsius(s.getTemperatureCelsius());
        res.setScreeningOutcome(s.getScreeningOutcome());
        res.setDeferralReason(s.getDeferralReason());
        res.setNotes(s.getNotes());
        return res;
    }
}
