package com.battery.passport.service;

import com.battery.passport.domain.audit.EventType;
import com.battery.passport.domain.battery.BatteryPack;
import com.battery.passport.domain.battery.BatteryStatus;
import com.battery.passport.domain.batch.Batch;
import com.battery.passport.repository.BatteryPackRepository;
import com.battery.passport.service.dto.CreateBatteryRequest;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class BatteryService {

    private final BatteryPackRepository batteryRepository;
    private final BatchService batchService;
    private final PassportService passportService;
    private final AuditService auditService;

    /** 合法的状态流转 */
    private static final Map<BatteryStatus, Set<BatteryStatus>> TRANSITIONS = Map.ofEntries(
            Map.entry(BatteryStatus.PENDING_ADMISSION, Set.of(BatteryStatus.ADMITTED)),
            Map.entry(BatteryStatus.ADMITTED, Set.of(BatteryStatus.PENDING_INSPECTION, BatteryStatus.PENDING_REPAIR, BatteryStatus.PENDING_SCRAP)),
            Map.entry(BatteryStatus.PENDING_INSPECTION, Set.of(BatteryStatus.INSPECTED, BatteryStatus.IN_PROCESS)),
            Map.entry(BatteryStatus.INSPECTED, Set.of(BatteryStatus.PENDING_SCORING, BatteryStatus.PENDING_SHIPMENT, BatteryStatus.PENDING_SEAL)),
            Map.entry(BatteryStatus.PENDING_SCORING, Set.of(BatteryStatus.PENDING_REVIEW, BatteryStatus.PENDING_REPAIR, BatteryStatus.PENDING_SHIPMENT, BatteryStatus.PENDING_SEAL, BatteryStatus.PENDING_SCRAP)),
            Map.entry(BatteryStatus.PENDING_REVIEW, Set.of(BatteryStatus.PENDING_SHIPMENT, BatteryStatus.PENDING_REPAIR, BatteryStatus.PENDING_SEAL, BatteryStatus.PENDING_SCRAP)),
            Map.entry(BatteryStatus.PENDING_REPAIR, Set.of(BatteryStatus.IN_PROCESS, BatteryStatus.ADMITTED)),
            Map.entry(BatteryStatus.PENDING_SEAL, Set.of(BatteryStatus.SEALED, BatteryStatus.IN_PROCESS)),
            Map.entry(BatteryStatus.PENDING_SCRAP, Set.of(BatteryStatus.SCRAPPED, BatteryStatus.IN_PROCESS)),
            Map.entry(BatteryStatus.PENDING_SHIPMENT, Set.of(BatteryStatus.SHIPPED, BatteryStatus.IN_PROCESS)),
            Map.entry(BatteryStatus.IN_PROCESS, Set.of(BatteryStatus.ADMITTED, BatteryStatus.INSPECTED, BatteryStatus.SEALED, BatteryStatus.SCRAPPED, BatteryStatus.SHIPPED)),
            Map.entry(BatteryStatus.FROZEN, Set.of(BatteryStatus.ADMITTED)),
            Map.entry(BatteryStatus.SHIPPED, Set.of()),
            Map.entry(BatteryStatus.SCRAPPED, Set.of()),
            Map.entry(BatteryStatus.SEALED, Set.of())
    );

    public BatteryService(BatteryPackRepository batteryRepository,
                          BatchService batchService,
                          PassportService passportService,
                          AuditService auditService) {
        this.batteryRepository = batteryRepository;
        this.batchService = batchService;
        this.passportService = passportService;
        this.auditService = auditService;
    }

    public BatteryPack create(CreateBatteryRequest req) {
        if (batteryRepository.findByCode(req.code()).isPresent()) {
            throw new IllegalArgumentException("电池包编号已存在: " + req.code());
        }

        Batch batch = batchService.getById(req.batchId());
        if (batch.isFrozen()) {
            throw new IllegalStateException("批次已冻结，无法添加电池包");
        }

        BatteryPack battery = new BatteryPack();
        battery.setCode(req.code());
        battery.setQrCode(req.qrCode());
        battery.setSource(req.source());
        battery.setBatch(batch);
        battery.setModel(req.model());
        battery.setRatedCapacityAh(req.ratedCapacityAh());
        battery.setAppearance(req.appearance());
        battery.setStatus(BatteryStatus.ADMITTED);
        battery.setAdmittedAt(Instant.now());

        BatteryPack saved = batteryRepository.save(battery);

        // Record lifecycle event
        auditService.record(saved, EventType.BATTERY_ADMITTED,
                "电池包入库登记: " + saved.getCode(), "system");

        // Create passport draft
        passportService.createForBattery(saved);

        return saved;
    }

    @Transactional(readOnly = true)
    public BatteryPack getById(Long id) {
        return batteryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("电池包不存在: " + id));
    }

    @Transactional(readOnly = true)
    public BatteryPack getByCode(String code) {
        return batteryRepository.findByCode(code)
                .orElseThrow(() -> new EntityNotFoundException("电池包不存在: " + code));
    }

    @Transactional(readOnly = true)
    public Page<BatteryPack> search(Long batchId, BatteryStatus status, String keyword, Pageable pageable) {
        return batteryRepository.search(batchId, status, keyword, pageable);
    }

    @Transactional(readOnly = true)
    public Page<BatteryPack> list(Pageable pageable) {
        return batteryRepository.findAll(pageable);
    }

    public BatteryPack updateStatus(Long id, BatteryStatus newStatus) {
        BatteryPack battery = getById(id);
        BatteryStatus oldStatus = battery.getStatus();

        Set<BatteryStatus> allowed = TRANSITIONS.getOrDefault(oldStatus, Set.of());
        if (!allowed.contains(newStatus)) {
            throw new IllegalStateException(
                    String.format("不允许从 %s 转换到 %s", oldStatus, newStatus));
        }

        battery.setStatus(newStatus);
        BatteryPack saved = batteryRepository.save(battery);

        auditService.record(saved, EventType.BATTERY_REGISTERED,
                "状态变更: " + oldStatus + " -> " + newStatus, "system");

        return saved;
    }

    @Transactional(readOnly = true)
    public long countByStatus(BatteryStatus status) {
        return batteryRepository.countByStatus(status);
    }
}
