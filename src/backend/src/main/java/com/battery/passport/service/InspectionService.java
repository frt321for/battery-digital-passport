package com.battery.passport.service;

import com.battery.passport.domain.audit.EventType;
import com.battery.passport.domain.battery.BatteryPack;
import com.battery.passport.domain.battery.BatteryStatus;
import com.battery.passport.domain.battery.InspectionRecord;
import com.battery.passport.repository.BatteryPackRepository;
import com.battery.passport.repository.InspectionRecordRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InspectionService {

    private final InspectionRecordRepository inspectionRepository;
    private final BatteryPackRepository batteryRepository;
    private final AuditService auditService;

    public InspectionService(InspectionRecordRepository inspectionRepository,
                             BatteryPackRepository batteryRepository,
                             AuditService auditService) {
        this.inspectionRepository = inspectionRepository;
        this.batteryRepository = batteryRepository;
        this.auditService = auditService;
    }

    public InspectionRecord create(Long batteryId, String inspector, String inspectionType,
                                    String items, String conclusion, String attachments, boolean needsRetest) {
        BatteryPack battery = batteryRepository.findById(batteryId)
                .orElseThrow(() -> new EntityNotFoundException("电池包不存在: " + batteryId));

        InspectionRecord record = new InspectionRecord();
        record.setBattery(battery);
        record.setInspector(inspector);
        record.setInspectionType(inspectionType);
        record.setItems(items);
        record.setConclusion(conclusion);
        record.setAttachments(attachments);
        record.setNeedsRetest(needsRetest);

        InspectionRecord saved = inspectionRepository.save(record);

        // 更新电池状态
        battery.setStatus(BatteryStatus.INSPECTED);
        batteryRepository.save(battery);

        auditService.record(battery, EventType.INSPECTION_UPLOADED,
                String.format("检测记录: 类型=%s, 结论=%s, 需复测=%s", inspectionType, conclusion, needsRetest),
                inspector);

        return saved;
    }

    @Transactional(readOnly = true)
    public List<InspectionRecord> getByBatteryId(Long batteryId) {
        return inspectionRepository.findByBatteryIdOrderByCreatedAtDesc(batteryId);
    }
}
