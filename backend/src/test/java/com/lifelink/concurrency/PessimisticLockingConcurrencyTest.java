package com.lifelink.concurrency;

import com.lifelink.common.exception.BadRequestException;
import com.lifelink.hospital.model.HospitalProfile;
import com.lifelink.hospital.repository.HospitalProfileRepository;
import com.lifelink.inventory.model.BloodUnit;
import com.lifelink.inventory.model.BloodUnitStatus;
import com.lifelink.inventory.model.ComponentType;
import com.lifelink.inventory.repository.BloodUnitRepository;
import com.lifelink.request.model.BloodRequest;
import com.lifelink.request.model.BloodRequestItem;
import com.lifelink.request.model.BloodRequestStatus;
import com.lifelink.request.model.RequestUrgency;
import com.lifelink.request.repository.BloodRequestItemRepository;
import com.lifelink.request.repository.BloodRequestRepository;
import com.lifelink.request.service.BloodRequestService;
import com.lifelink.user.model.Role;
import com.lifelink.user.model.User;
import com.lifelink.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class PessimisticLockingConcurrencyTest {

    @Autowired
    private BloodRequestService bloodRequestService;

    @Autowired
    private BloodUnitRepository bloodUnitRepository;

    @Autowired
    private BloodRequestRepository bloodRequestRepository;

    @Autowired
    private BloodRequestItemRepository bloodRequestItemRepository;

    @Autowired
    private HospitalProfileRepository hospitalProfileRepository;

    @Autowired
    private com.lifelink.donation.repository.DonationRepository donationRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("Pessimistic Locking: 10 concurrent reservation attempts on single unit yield exactly 1 success")
    void testConcurrentReservationRaceCondition() throws InterruptedException {
        // 1. Arrange: Create exactly 1 rare AB- unit in AVAILABLE status
        User admin = userRepository.findByRole(Role.ADMIN).get(0);
        HospitalProfile hospital = hospitalProfileRepository.findAll().get(0);
        com.lifelink.donation.model.Donation donation = donationRepository.findAll().get(0);

        BloodUnit rareUnit = new BloodUnit(
                donation,
                ComponentType.CRYOPRECIPITATE,
                "AB",
                "NEGATIVE",
                100,
                LocalDate.now(),
                "Vault-Special-Rare"
        );
        rareUnit.setStatus(BloodUnitStatus.AVAILABLE);
        rareUnit = bloodUnitRepository.save(rareUnit);

        // 2. Create 10 competing hospital request items
        int threadCount = 10;
        List<BloodRequestItem> items = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            BloodRequest req = new BloodRequest();
            req.setHospital(hospital);
            req.setUrgency(RequestUrgency.EMERGENCY);
            req.setRequiredByDate(LocalDate.now());
            req.setStatus(BloodRequestStatus.APPROVED);

            BloodRequestItem item = new BloodRequestItem();
            item.setBloodGroup("AB");
            item.setRhFactor("NEGATIVE");
            item.setComponentType(ComponentType.CRYOPRECIPITATE);
            item.setQuantityRequested(1);
            req.addItem(item);

            bloodRequestRepository.save(req);
            items.add(item);
        }

        // 3. Act: 10 threads fire concurrently
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(threadCount);

        AtomicInteger successCounter = new AtomicInteger(0);
        AtomicInteger failureCounter = new AtomicInteger(0);
        List<Throwable> exceptions = Collections.synchronizedList(new ArrayList<>());

        for (int i = 0; i < threadCount; i++) {
            final BloodRequestItem targetItem = items.get(i);
            executor.submit(() -> {
                try {
                    startLatch.await();
                    bloodRequestService.reserveUnitsForItem(targetItem.getId(), null, admin);
                    successCounter.incrementAndGet();
                } catch (BadRequestException ex) {
                    failureCounter.incrementAndGet();
                } catch (Throwable t) {
                    exceptions.add(t);
                } finally {
                    finishLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        boolean completed = finishLatch.await(15, TimeUnit.SECONDS);
        executor.shutdown();

        // 4. Assert
        assertTrue(completed, "All competing reservation threads must complete within timeout");
        assertTrue(exceptions.isEmpty(), "Unexpected exceptions occurred: " + exceptions);

        assertEquals(1, successCounter.get(), "Exactly 1 concurrent reservation should succeed");
        assertEquals(9, failureCounter.get(), "9 competing requests must be cleanly rejected due to stock depletion");

        // Verify state of the blood unit in DB
        BloodUnit finalUnit = bloodUnitRepository.findById(rareUnit.getId()).orElseThrow();
        assertEquals(BloodUnitStatus.RESERVED, finalUnit.getStatus(), "Blood unit must be in RESERVED status without corruption");
    }
}
