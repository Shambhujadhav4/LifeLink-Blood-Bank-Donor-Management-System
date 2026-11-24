package com.lifelink.common.config;

import com.lifelink.appointment.model.Appointment;
import com.lifelink.appointment.model.AppointmentStatus;
import com.lifelink.appointment.repository.AppointmentRepository;
import com.lifelink.donation.model.Donation;
import com.lifelink.donation.model.DonationType;
import com.lifelink.donation.repository.DonationRepository;
import com.lifelink.donor.model.DonorProfile;
import com.lifelink.donor.repository.DonorProfileRepository;
import com.lifelink.hospital.model.HospitalProfile;
import com.lifelink.hospital.repository.HospitalProfileRepository;
import com.lifelink.inventory.model.BloodUnit;
import com.lifelink.inventory.model.BloodUnitStatus;
import com.lifelink.inventory.model.ComponentType;
import com.lifelink.inventory.model.StockThreshold;
import com.lifelink.inventory.repository.BloodUnitRepository;
import com.lifelink.inventory.repository.StockThresholdRepository;
import com.lifelink.notification.model.Notification;
import com.lifelink.notification.model.NotificationType;
import com.lifelink.notification.repository.NotificationRepository;
import com.lifelink.request.model.*;
import com.lifelink.request.repository.BloodIssueRepository;
import com.lifelink.request.repository.BloodRequestItemRepository;
import com.lifelink.request.repository.BloodRequestRepository;
import com.lifelink.request.repository.BloodReservationRepository;
import com.lifelink.screening.model.DonationScreening;
import com.lifelink.screening.model.ScreeningOutcome;
import com.lifelink.screening.repository.DonationScreeningRepository;
import com.lifelink.user.model.AccountStatus;
import com.lifelink.user.model.Role;
import com.lifelink.user.model.User;
import com.lifelink.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final DonorProfileRepository donorProfileRepository;
    private final HospitalProfileRepository hospitalProfileRepository;
    private final AppointmentRepository appointmentRepository;
    private final DonationScreeningRepository screeningRepository;
    private final DonationRepository donationRepository;
    private final BloodUnitRepository bloodUnitRepository;
    private final StockThresholdRepository stockThresholdRepository;
    private final BloodRequestRepository bloodRequestRepository;
    private final BloodRequestItemRepository bloodRequestItemRepository;
    private final BloodReservationRepository bloodReservationRepository;
    private final BloodIssueRepository bloodIssueRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            DonorProfileRepository donorProfileRepository,
            HospitalProfileRepository hospitalProfileRepository,
            AppointmentRepository appointmentRepository,
            DonationScreeningRepository screeningRepository,
            DonationRepository donationRepository,
            BloodUnitRepository bloodUnitRepository,
            StockThresholdRepository stockThresholdRepository,
            BloodRequestRepository bloodRequestRepository,
            BloodRequestItemRepository bloodRequestItemRepository,
            BloodReservationRepository bloodReservationRepository,
            BloodIssueRepository bloodIssueRepository,
            NotificationRepository notificationRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.donorProfileRepository = donorProfileRepository;
        this.hospitalProfileRepository = hospitalProfileRepository;
        this.appointmentRepository = appointmentRepository;
        this.screeningRepository = screeningRepository;
        this.donationRepository = donationRepository;
        this.bloodUnitRepository = bloodUnitRepository;
        this.stockThresholdRepository = stockThresholdRepository;
        this.bloodRequestRepository = bloodRequestRepository;
        this.bloodRequestItemRepository = bloodRequestItemRepository;
        this.bloodReservationRepository = bloodReservationRepository;
        this.bloodIssueRepository = bloodIssueRepository;
        this.notificationRepository = notificationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Starting LifeLink Clinical Dataset Seeder (Stage 14)...");

        // 1. Seed Safety Stock Thresholds
        seedStockThresholds();

        // 2. Seed Default Administrator
        User admin = seedAdmin();

        // 3. Seed Registered Donors
        DonorProfile johnDonor = seedDonor(
                "donor@lifelink.org", "Donor@12345", "John", "Doe",
                LocalDate.of(1995, 5, 15), "MALE", "O", "POSITIVE", "+1-555-0199",
                "124 Main St", "Springfield", "IL", "62701", 3, LocalDate.now().minusDays(70), "ELIGIBLE", null, null
        );

        DonorProfile sarahDonor = seedDonor(
                "sarah.j@example.com", "Donor@12345", "Sarah", "Jenkins",
                LocalDate.of(1998, 8, 22), "FEMALE", "A", "POSITIVE", "+1-555-0244",
                "452 Michigan Ave", "Chicago", "IL", "60601", 5, LocalDate.now().minusDays(90), "ELIGIBLE", null, null
        );

        DonorProfile davidDonor = seedDonor(
                "david.k@example.com", "Donor@12345", "David", "Kim",
                LocalDate.of(1990, 11, 3), "MALE", "B", "NEGATIVE", "+1-555-0377",
                "789 Oak Ln", "Naperville", "IL", "60540", 1, LocalDate.now().minusDays(20), "TEMPORARILY_DEFERRED",
                "Recent dental surgery recovery", LocalDate.now().plusDays(20)
        );

        // 4. Seed Partner Hospital Facilities
        HospitalProfile metroHospital = seedHospital(
                "hospital@lifelink.org", "Hospital@12345", "Metro General Hospital",
                "LIC-IL-2024-9842", "+1-555-9000", "er@metrogeneral.org",
                "500 Health Blvd", "Chicago", "IL", "60611", "VERIFIED"
        );

        HospitalProfile apexHospital = seedHospital(
                "trauma@apexhealth.org", "Hospital@12345", "Apex Emergency Trauma Center",
                "LIC-IL-2023-1102", "+1-555-9111", "dispatch@apexhealth.org",
                "100 Emergency Way", "Springfield", "IL", "62702", "VERIFIED"
        );

        HospitalProfile stJudeClinic = seedHospital(
                "clinic@stjude.org", "Hospital@12345", "St. Jude Regional Clinic",
                "LIC-IL-2024-0043", "+1-555-8822", "admin@stjude.org",
                "220 Clinic Rd", "Peoria", "IL", "61602", "PENDING"
        );

        // 5. Seed Historical Donations & Screenings
        Donation donationJohn = seedDonation(johnDonor, admin, LocalDate.now().minusDays(70), 450, DonationType.WHOLE_BLOOD);
        Donation donationSarah = seedDonation(sarahDonor, admin, LocalDate.now().minusDays(90), 450, DonationType.WHOLE_BLOOD);

        // 6. Seed Appointments
        seedAppointments(johnDonor, sarahDonor);

        // 7. Seed Blood Units in Inventory
        seedBloodInventory(donationJohn, donationSarah);

        // 8. Seed Requisitions & Reservations
        seedRequisitions(metroHospital, apexHospital, admin);

        // 9. Seed In-App Notifications
        seedNotifications(admin, johnDonor.getUser(), metroHospital.getUser());

        log.info("LifeLink Clinical Dataset Seeder completed successfully.");
    }

    private User seedAdmin() {
        return userRepository.findByEmail("admin@lifelink.org").orElseGet(() -> {
            User admin = new User("admin@lifelink.org", passwordEncoder.encode("Admin@12345"), Role.ADMIN);
            admin.setEmailVerified(true);
            admin.setAccountStatus(AccountStatus.ACTIVE);
            return userRepository.save(admin);
        });
    }

    private void seedStockThresholds() {
        if (stockThresholdRepository.count() == 0) {
            String[] bloodGroups = {"A", "B", "AB", "O"};
            String[] rhFactors = {"POSITIVE", "NEGATIVE"};
            ComponentType[] components = ComponentType.values();

            List<StockThreshold> thresholds = new ArrayList<>();
            for (String bg : bloodGroups) {
                for (String rh : rhFactors) {
                    for (ComponentType comp : components) {
                        int min = (bg.equals("O") && comp == ComponentType.RED_BLOOD_CELLS) ? 8 : 5;
                        thresholds.add(new StockThreshold(bg, rh, comp, min));
                    }
                }
            }
            stockThresholdRepository.saveAll(thresholds);
            log.info("Provisioned {} safety stock thresholds.", thresholds.size());
        }
    }

    private DonorProfile seedDonor(
            String email, String password, String firstName, String lastName,
            LocalDate dob, String gender, String bloodGroup, String rhFactor, String phone,
            String address, String city, String state, String zip,
            int totalDonations, LocalDate lastDonation, String eligibilityStatus,
            String deferralReason, LocalDate deferralEnd) {

        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User u = new User(email, passwordEncoder.encode(password), Role.DONOR);
            u.setEmailVerified(true);
            u.setAccountStatus(AccountStatus.ACTIVE);
            return userRepository.save(u);
        });

        return donorProfileRepository.findByUser(user).orElseGet(() -> {
            DonorProfile profile = new DonorProfile(user, firstName, lastName, dob, gender, phone);
            profile.setAddressLine1(address);
            profile.setCity(city);
            profile.setState(state);
            profile.setZipCode(zip);
            profile.setBloodGroup(bloodGroup);
            profile.setRhFactor(rhFactor);
            profile.setTotalDonations(totalDonations);
            profile.setLastDonationDate(lastDonation);
            profile.setEligibilityStatus(eligibilityStatus);
            profile.setDeferralEndDate(deferralEnd);
            return donorProfileRepository.save(profile);
        });
    }

    private HospitalProfile seedHospital(
            String email, String password, String hospitalName, String license,
            String phone, String contactEmail, String address, String city, String state, String zip,
            String verificationStatus) {

        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User u = new User(email, passwordEncoder.encode(password), Role.HOSPITAL);
            u.setEmailVerified(true);
            u.setAccountStatus(AccountStatus.ACTIVE);
            return userRepository.save(u);
        });

        return hospitalProfileRepository.findByUser(user).orElseGet(() -> {
            HospitalProfile profile = new HospitalProfile(user, hospitalName, license, phone, address, city, state, zip);
            profile.setContactEmail(contactEmail);
            profile.setVerificationStatus(verificationStatus);
            return hospitalProfileRepository.save(profile);
        });
    }

    private Donation seedDonation(DonorProfile donor, User staff, LocalDate date, int volumeMl, DonationType type) {
        if (donationRepository.findByDonorOrderByDonationDateDesc(donor, org.springframework.data.domain.Pageable.unpaged()).isEmpty()) {
            Appointment appt = new Appointment();
            appt.setDonor(donor);
            appt.setPreferredDate(date);
            appt.setPreferredTimeSlot("09:00 - 10:00");
            appt.setScheduledDate(date);
            appt.setStatus(AppointmentStatus.COMPLETED);
            appt = appointmentRepository.save(appt);

            DonationScreening screening = new DonationScreening();
            screening.setAppointment(appt);
            screening.setDonor(donor);
            screening.setScreenedBy(staff);
            screening.setHemoglobinLevel(new BigDecimal("14.5"));
            screening.setBloodPressureSystolic(120);
            screening.setBloodPressureDiastolic(80);
            screening.setPulseRate(72);
            screening.setWeightKg(new BigDecimal("74.0"));
            screening.setTemperatureCelsius(new BigDecimal("36.6"));
            screening.setScreeningOutcome(ScreeningOutcome.PASS);
            screening = screeningRepository.save(screening);

            Donation donation = new Donation();
            donation.setScreening(screening);
            donation.setDonor(donor);
            donation.setRecordedBy(staff);
            donation.setVolumeMl(volumeMl);
            donation.setDonationType(type);
            donation.setNotes("Phlebotomy collection completed with zero adverse reactions.");
            return donationRepository.save(donation);
        }
        return donationRepository.findAll().get(0);
    }

    private void seedAppointments(DonorProfile john, DonorProfile sarah) {
        if (appointmentRepository.countByDonor(john) <= 1) {
            Appointment appt1 = new Appointment();
            appt1.setDonor(john);
            appt1.setPreferredDate(LocalDate.now().plusDays(5));
            appt1.setPreferredTimeSlot("10:00 - 11:00");
            appt1.setScheduledDate(LocalDate.now().plusDays(5));
            appt1.setStatus(AppointmentStatus.CONFIRMED);
            appointmentRepository.save(appt1);

            Appointment appt2 = new Appointment();
            appt2.setDonor(sarah);
            appt2.setPreferredDate(LocalDate.now().plusDays(12));
            appt2.setPreferredTimeSlot("14:00 - 15:00");
            appt2.setStatus(AppointmentStatus.REQUESTED);
            appointmentRepository.save(appt2);
        }
    }

    private void seedBloodInventory(Donation donationJohn, Donation donationSarah) {
        if (bloodUnitRepository.count() == 0) {
            List<BloodUnit> units = new ArrayList<>();
            LocalDate today = LocalDate.now();

            // Quarantined Units (Pending Lab Release Review)
            units.add(createUnit(donationJohn, ComponentType.RED_BLOOD_CELLS, "O", "POSITIVE", 300, today, today.plusDays(42), BloodUnitStatus.QUARANTINED, "Quarantine-Rack-Q1"));
            units.add(createUnit(donationSarah, ComponentType.PLATELETS, "A", "POSITIVE", 50, today, today.plusDays(5), BloodUnitStatus.QUARANTINED, "Quarantine-Rack-Q2"));

            // Available Stock (RBCs, Whole Blood, Platelets, Plasma across groups)
            String[] groups = {"O", "A", "B", "AB"};
            for (String bg : groups) {
                units.add(createUnit(donationJohn, ComponentType.RED_BLOOD_CELLS, bg, "POSITIVE", 300, today.minusDays(5), today.plusDays(37), BloodUnitStatus.AVAILABLE, "Cold-Vault-RBC-" + bg));
                units.add(createUnit(donationJohn, ComponentType.RED_BLOOD_CELLS, bg, "POSITIVE", 300, today.minusDays(3), today.plusDays(39), BloodUnitStatus.AVAILABLE, "Cold-Vault-RBC-" + bg));
                units.add(createUnit(donationJohn, ComponentType.RED_BLOOD_CELLS, bg, "NEGATIVE", 300, today.minusDays(4), today.plusDays(38), BloodUnitStatus.AVAILABLE, "Cold-Vault-RBC-" + bg + "neg"));
                units.add(createUnit(donationJohn, ComponentType.WHOLE_BLOOD, bg, "POSITIVE", 450, today.minusDays(2), today.plusDays(33), BloodUnitStatus.AVAILABLE, "Cold-Vault-WB-" + bg));
                units.add(createUnit(donationJohn, ComponentType.PLASMA, bg, "POSITIVE", 250, today.minusDays(20), today.plusDays(345), BloodUnitStatus.AVAILABLE, "UltraCold-Plasma-P1"));
                units.add(createUnit(donationSarah, ComponentType.PLATELETS, bg, "POSITIVE", 50, today.minusDays(1), today.plusDays(4), BloodUnitStatus.AVAILABLE, "Agitator-Tray-PLT1"));
            }

            bloodUnitRepository.saveAll(units);
            log.info("Provisioned {} clinical blood units across all product lines.", units.size());
        }
    }

    private BloodUnit createUnit(Donation d, ComponentType comp, String bg, String rh, int vol, LocalDate col, LocalDate exp, BloodUnitStatus status, String loc) {
        BloodUnit u = new BloodUnit(d, comp, bg, rh, vol, col, loc);
        u.setExpiryDate(exp);
        u.setStatus(status);
        return u;
    }

    private void seedRequisitions(HospitalProfile metro, HospitalProfile apex, User admin) {
        if (bloodRequestRepository.count() == 0) {
            // Requisition 1: Emergency from Metro General
            BloodRequest req1 = new BloodRequest();
            req1.setHospital(metro);
            req1.setUrgency(RequestUrgency.EMERGENCY);
            req1.setRequiredByDate(LocalDate.now());
            req1.setStatus(BloodRequestStatus.PARTIALLY_APPROVED);
            req1.setAdminNotes("Emergency Trauma surgery: OT-3");

            BloodRequestItem item1 = new BloodRequestItem();
            item1.setBloodGroup("O");
            item1.setRhFactor("POSITIVE");
            item1.setComponentType(ComponentType.RED_BLOOD_CELLS);
            item1.setQuantityRequested(2);
            item1.setQuantityApproved(2);
            item1.setQuantityFulfilled(1);
            req1.addItem(item1);

            req1 = bloodRequestRepository.save(req1);

            // Reserve unit & Issue unit
            List<BloodUnit> availO = bloodUnitRepository.findByStatusAndBloodGroupAndRhFactorAndComponentType(
                    BloodUnitStatus.AVAILABLE, "O", "POSITIVE", ComponentType.RED_BLOOD_CELLS);

            if (availO.size() >= 2) {
                // Unit 1 issued
                BloodUnit unitIssued = availO.get(0);
                unitIssued.setStatus(BloodUnitStatus.ISSUED);
                bloodUnitRepository.save(unitIssued);

                BloodReservation res1 = new BloodReservation(item1, unitIssued, admin);
                res1.setStatus(ReservationStatus.ISSUED);
                res1 = bloodReservationRepository.save(res1);

                BloodIssue issue = new BloodIssue(res1, admin, "Robert Smith / MRN-8812", "Emergency Trauma Transfusion OT-3");
                bloodIssueRepository.save(issue);

                // Unit 2 actively reserved
                BloodUnit unitReserved = availO.get(1);
                unitReserved.setStatus(BloodUnitStatus.RESERVED);
                bloodUnitRepository.save(unitReserved);

                BloodReservation res2 = new BloodReservation(item1, unitReserved, admin);
                res2.setStatus(ReservationStatus.ACTIVE);
                bloodReservationRepository.save(res2);
            }

            // Requisition 2: Urgent from Apex Trauma
            BloodRequest req2 = new BloodRequest();
            req2.setHospital(apex);
            req2.setUrgency(RequestUrgency.URGENT);
            req2.setRequiredByDate(LocalDate.now().plusDays(1));
            req2.setStatus(BloodRequestStatus.PENDING);
            req2.setAdminNotes("Scheduled cardiac bypass surgery");

            BloodRequestItem item2 = new BloodRequestItem();
            item2.setBloodGroup("A");
            item2.setRhFactor("POSITIVE");
            item2.setComponentType(ComponentType.PLATELETS);
            item2.setQuantityRequested(2);
            req2.addItem(item2);

            bloodRequestRepository.save(req2);
            log.info("Provisioned initial hospital requisitions with reservations & issuance.");
        }
    }

    private void seedNotifications(User admin, User donor, User hospital) {
        if (notificationRepository.count() == 0) {
            notificationRepository.save(new Notification(
                    admin, "System Initialization", "LifeLink Monolith successfully initialized with clinical datasets.",
                    NotificationType.GENERAL, "SYSTEM", null
            ));
            notificationRepository.save(new Notification(
                    admin, "New Emergency Requisition", "Metro General Hospital submitted an EMERGENCY requisition for O+ RBCs.",
                    NotificationType.REQUEST, "BLOOD_REQUEST", null
            ));
            notificationRepository.save(new Notification(
                    donor, "Session Scheduled", "Your donation appointment has been confirmed for next week.",
                    NotificationType.APPOINTMENT, "APPOINTMENT", null
            ));
            notificationRepository.save(new Notification(
                    hospital, "Facility Verified", "Your healthcare facility credentials have been verified. Requisition access is active.",
                    NotificationType.VERIFICATION, "HOSPITAL_PROFILE", null
            ));
        }
    }
}
