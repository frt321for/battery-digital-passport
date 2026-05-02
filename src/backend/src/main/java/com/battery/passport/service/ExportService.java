package com.battery.passport.service;

import com.battery.passport.domain.battery.BatteryPack;
import com.battery.passport.domain.passport.DigitalPassport;
import com.battery.passport.domain.scoring.ScoringRecord;
import com.battery.passport.domain.workorder.WorkOrder;
import com.battery.passport.repository.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ExportService {

    private final BatteryPackRepository batteryRepository;
    private final DigitalPassportRepository passportRepository;
    private final ScoringRecordRepository scoringRepository;
    private final WorkOrderRepository workOrderRepository;
    private final LifecycleEventRepository eventRepository;

    public ExportService(BatteryPackRepository batteryRepository,
                         DigitalPassportRepository passportRepository,
                         ScoringRecordRepository scoringRepository,
                         WorkOrderRepository workOrderRepository,
                         LifecycleEventRepository eventRepository) {
        this.batteryRepository = batteryRepository;
        this.passportRepository = passportRepository;
        this.scoringRepository = scoringRepository;
        this.workOrderRepository = workOrderRepository;
        this.eventRepository = eventRepository;
    }

    /**
     * 生成出库档案数据（JSON 格式）
     */
    public Map<String, Object> generateExportArchive(Long batteryId) {
        BatteryPack battery = batteryRepository.findById(batteryId)
                .orElseThrow(() -> new EntityNotFoundException("电池包不存在: " + batteryId));

        DigitalPassport passport = passportRepository.findByBatteryId(batteryId).orElse(null);
        List<ScoringRecord> scoringHistory = scoringRepository.findByBatteryIdOrderByCreatedAtDesc(batteryId);
        List<WorkOrder> workOrders = workOrderRepository.findByBatteryId(batteryId);
        var events = eventRepository.findByBatteryIdOrderByCreatedAtDesc(batteryId);

        Map<String, Object> archive = new LinkedHashMap<>();
        archive.put("exportTime", new Date().toString());
        archive.put("battery", Map.of(
                "code", battery.getCode(),
                "model", battery.getModel() != null ? battery.getModel() : "",
                "source", battery.getSource() != null ? battery.getSource() : "",
                "status", battery.getStatus().name(),
                "ratedCapacityAh", battery.getRatedCapacityAh() != null ? battery.getRatedCapacityAh() : 0
        ));

        if (passport != null) {
            archive.put("passport", Map.of(
                    "passportNo", passport.getPassportNo(),
                    "version", passport.getVersion(),
                    "status", passport.getStatus().name(),
                    "externalRef", passport.getExternalRef() != null ? passport.getExternalRef() : ""
            ));
        }

        if (!scoringHistory.isEmpty()) {
            ScoringRecord latest = scoringHistory.get(0);
            archive.put("scoring", Map.of(
                    "conclusion", latest.getConclusion().name(),
                    "riskLevel", latest.getRiskLevel().name(),
                    "overridden", latest.isOverridden(),
                    "overrideReason", latest.getOverrideReason() != null ? latest.getOverrideReason() : ""
            ));
        }

        archive.put("workOrders", workOrders.stream()
                .map(wo -> Map.of(
                        "type", wo.getType().name(),
                        "status", wo.getStatus().name(),
                        "result", wo.getResult() != null ? wo.getResult() : "",
                        "assignee", wo.getAssignee() != null ? wo.getAssignee() : ""
                ))
                .toList());

        archive.put("lifecycleEvents", events.stream()
                .limit(50)
                .map(e -> Map.of(
                        "type", e.getEventType().name(),
                        "payload", e.getPayload() != null ? e.getPayload() : "",
                        "operator", e.getOperator() != null ? e.getOperator() : "",
                        "time", e.getCreatedAt().toString()
                ))
                .toList());

        return archive;
    }
}
