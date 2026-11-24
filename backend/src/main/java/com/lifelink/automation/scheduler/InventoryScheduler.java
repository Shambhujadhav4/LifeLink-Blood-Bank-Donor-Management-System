package com.lifelink.automation.scheduler;

import com.lifelink.inventory.model.BloodUnit;
import com.lifelink.inventory.model.BloodUnitStatus;
import com.lifelink.inventory.model.StockThreshold;
import com.lifelink.inventory.repository.BloodUnitRepository;
import com.lifelink.inventory.repository.StockThresholdRepository;
import com.lifelink.notification.model.NotificationType;
import com.lifelink.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
public class InventoryScheduler {

    private static final Logger log = LoggerFactory.getLogger(InventoryScheduler.class);

    private final BloodUnitRepository bloodUnitRepository;
    private final StockThresholdRepository stockThresholdRepository;
    private final NotificationService notificationService;

    public InventoryScheduler(
            BloodUnitRepository bloodUnitRepository,
            StockThresholdRepository stockThresholdRepository,
            NotificationService notificationService) {
        this.bloodUnitRepository = bloodUnitRepository;
        this.stockThresholdRepository = stockThresholdRepository;
        this.notificationService = notificationService;
    }

    /**
     * Nightly job executed at 01:00 AM to identify expired units and update status.
     */
    @Scheduled(cron = "0 0 1 * * ?")
    @Transactional
    public void runDailyExpiryCheck() {
        log.info("Starting daily automated blood unit expiration sweep...");
        LocalDate today = LocalDate.now();

        List<BloodUnit> expiredAvailable = bloodUnitRepository.findByStatusAndExpiryDateBefore(BloodUnitStatus.AVAILABLE, today.plusDays(1));
        List<BloodUnit> expiredQuarantined = bloodUnitRepository.findByStatusAndExpiryDateBefore(BloodUnitStatus.QUARANTINED, today.plusDays(1));

        int totalExpired = 0;

        for (BloodUnit unit : expiredAvailable) {
            unit.setStatus(BloodUnitStatus.EXPIRED);
            bloodUnitRepository.save(unit);
            totalExpired++;
        }

        for (BloodUnit unit : expiredQuarantined) {
            unit.setStatus(BloodUnitStatus.EXPIRED);
            bloodUnitRepository.save(unit);
            totalExpired++;
        }

        if (totalExpired > 0) {
            log.warn("Auto-transitioned {} expired blood units to EXPIRED status.", totalExpired);
            notificationService.notifyAllAdmins(
                    "Blood Units Expired",
                    totalExpired + " blood unit(s) reached expiration on or before " + today + " and have been moved to EXPIRED status.",
                    NotificationType.EXPIRY,
                    "BLOOD_UNIT",
                    null
            );
        } else {
            log.info("No expired units found during daily sweep.");
        }
    }

    /**
     * Daily morning job executed at 06:00 AM to verify minimum inventory threshold alerts.
     */
    @Scheduled(cron = "0 0 6 * * ?")
    @Transactional(readOnly = true)
    public void runStockThresholdCheck() {
        log.info("Starting daily inventory threshold validation audit...");
        List<StockThreshold> thresholds = stockThresholdRepository.findAll();

        int alertsTriggered = 0;

        for (StockThreshold threshold : thresholds) {
            long currentAvailable = bloodUnitRepository.countByStatusAndBloodGroupAndRhFactorAndComponentType(
                    BloodUnitStatus.AVAILABLE,
                    threshold.getBloodGroup(),
                    threshold.getRhFactor(),
                    threshold.getComponentType()
            );

            if (currentAvailable < threshold.getMinimumUnits()) {
                alertsTriggered++;
                log.warn("Low stock alert for {}{}, {}: current available = {}, threshold = {}",
                        threshold.getBloodGroup(), threshold.getRhFactor(), threshold.getComponentType(), currentAvailable, threshold.getMinimumUnits());

                notificationService.notifyAllAdmins(
                        "Critical Low Stock Alert: " + threshold.getBloodGroup() + " (" + threshold.getRhFactor() + ") " + threshold.getComponentType(),
                        "Available inventory (" + currentAvailable + " units) is below the configured safety threshold of " + threshold.getMinimumUnits() + " units.",
                        NotificationType.LOW_STOCK,
                        "STOCK_THRESHOLD",
                        threshold.getId()
                );
            }
        }

        log.info("Completed inventory threshold check. Alerts triggered: {}", alertsTriggered);
    }
}
