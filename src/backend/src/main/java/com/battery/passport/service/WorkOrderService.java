package com.battery.passport.service;

import com.battery.passport.domain.audit.EventType;
import com.battery.passport.domain.battery.BatteryPack;
import com.battery.passport.domain.battery.BatteryStatus;
import com.battery.passport.domain.batch.Batch;
import com.battery.passport.domain.passport.DigitalPassport;
import com.battery.passport.domain.passport.PassportStatus;
import com.battery.passport.domain.workorder.WorkOrder;
import com.battery.passport.domain.workorder.WorkOrderStatus;
import com.battery.passport.domain.workorder.WorkOrderType;
import com.battery.passport.repository.BatteryPackRepository;
import com.battery.passport.repository.DigitalPassportRepository;
import com.battery.passport.repository.WorkOrderRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class WorkOrderService {

    private final WorkOrderRepository workOrderRepository;
    private final BatteryPackRepository batteryRepository;
    private final DigitalPassportRepository passportRepository;
    private final AuditService auditService;

    /** 合法的状态流转 */
    private static final Map<WorkOrderStatus, Set<WorkOrderStatus>> TRANSITIONS = Map.of(
            WorkOrderStatus.PENDING, Set.of(WorkOrderStatus.IN_PROGRESS, WorkOrderStatus.CANCELLED),
            WorkOrderStatus.IN_PROGRESS, Set.of(WorkOrderStatus.REVIEW, WorkOrderStatus.COMPLETED, WorkOrderStatus.CANCELLED),
            WorkOrderStatus.REVIEW, Set.of(WorkOrderStatus.COMPLETED, WorkOrderStatus.REJECTED),
            WorkOrderStatus.REJECTED, Set.of(WorkOrderStatus.IN_PROGRESS, WorkOrderStatus.CANCELLED),
            WorkOrderStatus.COMPLETED, Set.of(),
            WorkOrderStatus.CANCELLED, Set.of()
    );

    /** 工单类型到电池状态的映射 */
    private static final Map<WorkOrderType, BatteryStatus> TYPE_TO_BATTERY_STATUS = Map.of(
            WorkOrderType.REPAIR, BatteryStatus.PENDING_REPAIR,
            WorkOrderType.RETEST, BatteryStatus.PENDING_INSPECTION,
            WorkOrderType.EXPORT_CHECK, BatteryStatus.PENDING_SHIPMENT,
            WorkOrderType.SCRAP, BatteryStatus.PENDING_SCRAP,
            WorkOrderType.SEAL, BatteryStatus.PENDING_SEAL
    );

    public WorkOrderService(WorkOrderRepository workOrderRepository,
                            BatteryPackRepository batteryRepository,
                            DigitalPassportRepository passportRepository,
                            AuditService auditService) {
        this.workOrderRepository = workOrderRepository;
        this.batteryRepository = batteryRepository;
        this.passportRepository = passportRepository;
        this.auditService = auditService;
    }

    public WorkOrder create(WorkOrderType type, Long batteryId, Long batchId, String description, String assignee) {
        WorkOrder order = new WorkOrder();
        order.setType(type);
        order.setStatus(WorkOrderStatus.PENDING);
        order.setDescription(description);
        order.setAssignee(assignee);

        if (batteryId != null) {
            BatteryPack battery = batteryRepository.findById(batteryId)
                    .orElseThrow(() -> new EntityNotFoundException("电池包不存在: " + batteryId));
            order.setBattery(battery);

            // 出库检查前置校验：必须有生效护照且无未处理告警
            if (type == WorkOrderType.EXPORT_CHECK) {
                DigitalPassport passport = passportRepository.findByBatteryId(batteryId).orElse(null);
                if (passport == null || passport.getStatus() != PassportStatus.ACTIVE) {
                    throw new IllegalStateException("电池包无生效护照，无法创建出库工单");
                }
            }

            // 更新电池状态
            BatteryStatus newStatus = TYPE_TO_BATTERY_STATUS.get(type);
            if (newStatus != null) {
                battery.setStatus(newStatus);
                batteryRepository.save(battery);
            }
        }

        WorkOrder saved = workOrderRepository.save(order);

        if (batteryId != null) {
            auditService.record(order.getBattery(), EventType.WORK_ORDER_CREATED,
                    String.format("工单创建: 类型=%s", type), assignee != null ? assignee : "system");
        }

        return saved;
    }

    public WorkOrder transition(Long orderId, WorkOrderStatus newStatus, String result, String operator) {
        WorkOrder order = workOrderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("工单不存在: " + orderId));

        WorkOrderStatus oldStatus = order.getStatus();
        Set<WorkOrderStatus> allowed = TRANSITIONS.getOrDefault(oldStatus, Set.of());
        if (!allowed.contains(newStatus)) {
            throw new IllegalStateException(
                    String.format("不允许从 %s 转换到 %s", oldStatus, newStatus));
        }

        order.setStatus(newStatus);
        if (result != null) order.setResult(result);

        WorkOrder saved = workOrderRepository.save(order);

        // 完成时更新电池状态
        if (newStatus == WorkOrderStatus.COMPLETED && order.getBattery() != null) {
            updateBatteryOnComplete(order);
        }

        auditService.record(order.getBattery(), EventType.WORK_ORDER_COMPLETED,
                String.format("工单状态变更: %s -> %s", oldStatus, newStatus),
                operator != null ? operator : "system");

        return saved;
    }

    @Transactional(readOnly = true)
    public WorkOrder getById(Long id) {
        return workOrderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("工单不存在: " + id));
    }

    @Transactional(readOnly = true)
    public Page<WorkOrder> list(WorkOrderStatus status, Pageable pageable) {
        if (status != null) return workOrderRepository.findByStatus(status, pageable);
        return workOrderRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<WorkOrder> getByBatteryId(Long batteryId, Pageable pageable) {
        return workOrderRepository.findByBatteryId(batteryId, pageable);
    }

    @Transactional(readOnly = true)
    public long countByStatus(WorkOrderStatus status) {
        return workOrderRepository.countByStatus(status);
    }

    private void updateBatteryOnComplete(WorkOrder order) {
        BatteryPack battery = order.getBattery();
        switch (order.getType()) {
            case RETEST -> {
                battery.setStatus(BatteryStatus.INSPECTED);
                auditService.record(battery, EventType.RETEST_PASSED, "复测通过", "system");
            }
            case REPAIR -> {
                battery.setStatus(BatteryStatus.ADMITTED);
                auditService.record(battery, EventType.REPAIR_COMPLETED, "返修完成", "system");
            }
            case EXPORT_CHECK -> battery.setStatus(BatteryStatus.PENDING_SHIPMENT);
            case SCRAP -> battery.setStatus(BatteryStatus.SCRAPPED);
            case SEAL -> battery.setStatus(BatteryStatus.SEALED);
            default -> {}
        }
        batteryRepository.save(battery);
    }
}
