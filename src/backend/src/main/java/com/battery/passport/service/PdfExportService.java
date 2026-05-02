package com.battery.passport.service;

import com.battery.passport.domain.battery.BatteryPack;
import com.battery.passport.domain.passport.DigitalPassport;
import com.battery.passport.domain.scoring.ScoringRecord;
import com.battery.passport.domain.workorder.WorkOrder;
import com.battery.passport.repository.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class PdfExportService {

    private final BatteryPackRepository batteryRepository;
    private final DigitalPassportRepository passportRepository;
    private final ScoringRecordRepository scoringRepository;
    private final WorkOrderRepository workOrderRepository;
    private final LifecycleEventRepository eventRepository;

    public PdfExportService(BatteryPackRepository batteryRepository,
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
     * 生成纯文本格式的出库档案（可直接下载）
     */
    public byte[] generateTextArchive(Long batteryId) {
        BatteryPack battery = batteryRepository.findById(batteryId)
                .orElseThrow(() -> new EntityNotFoundException("电池包不存在: " + batteryId));

        DigitalPassport passport = passportRepository.findByBatteryId(batteryId).orElse(null);
        List<ScoringRecord> scoringHistory = scoringRepository.findByBatteryIdOrderByCreatedAtDesc(batteryId);
        List<WorkOrder> workOrders = workOrderRepository.findByBatteryId(batteryId);
        var events = eventRepository.findByBatteryIdOrderByCreatedAtDesc(batteryId);

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("  退役电池出库档案\n");
        sb.append("========================================\n\n");

        sb.append("【基本信息】\n");
        sb.append("  电池编号: ").append(battery.getCode()).append("\n");
        sb.append("  型号: ").append(battery.getModel() != null ? battery.getModel() : "-").append("\n");
        sb.append("  来源: ").append(battery.getSource() != null ? battery.getSource() : "-").append("\n");
        sb.append("  额定容量: ").append(battery.getRatedCapacityAh() != null ? battery.getRatedCapacityAh() + " Ah" : "-").append("\n");
        sb.append("  外观状态: ").append(battery.getAppearance() != null ? battery.getAppearance() : "-").append("\n");
        sb.append("  当前状态: ").append(battery.getStatus()).append("\n\n");

        if (passport != null) {
            sb.append("【数字护照】\n");
            sb.append("  护照编号: ").append(passport.getPassportNo()).append("\n");
            sb.append("  版本: v").append(passport.getVersion()).append("\n");
            sb.append("  状态: ").append(passport.getStatus()).append("\n");
            sb.append("  外部编号: ").append(passport.getExternalRef() != null ? passport.getExternalRef() : "未设置").append("\n\n");
        }

        if (!scoringHistory.isEmpty()) {
            ScoringRecord latest = scoringHistory.get(0);
            sb.append("【评分结果】\n");
            sb.append("  结论: ").append(latest.getConclusion()).append("\n");
            sb.append("  风险等级: ").append(latest.getRiskLevel()).append("\n");
            sb.append("  命中规则: ").append(latest.getHitRules() != null ? latest.getHitRules() : "无").append("\n");
            sb.append("  人工覆盖: ").append(latest.isOverridden() ? "是（" + latest.getOverriddenBy() + "）" : "否").append("\n\n");
        }

        if (!workOrders.isEmpty()) {
            sb.append("【工单记录】\n");
            for (WorkOrder wo : workOrders) {
                sb.append("  - ").append(wo.getType()).append(" | ").append(wo.getStatus())
                  .append(" | ").append(wo.getAssignee() != null ? wo.getAssignee() : "未分配")
                  .append(" | ").append(wo.getResult() != null ? wo.getResult() : "进行中").append("\n");
            }
            sb.append("\n");
        }

        sb.append("【生命周期事件】\n");
        for (var event : events) {
            sb.append("  - [").append(event.getEventType()).append("] ")
              .append(event.getPayload() != null ? event.getPayload() : "").append(" @ ")
              .append(event.getCreatedAt()).append("\n");
        }

        sb.append("\n========================================\n");
        sb.append("  生成时间: ").append(java.time.Instant.now()).append("\n");
        sb.append("  本报告由退役电池数字护照平台自动生成\n");
        sb.append("========================================\n");

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 生成 CSV 格式的电池列表导出
     */
    public byte[] generateCsvExport(Long batchId) {
        List<BatteryPack> batteries;
        if (batchId != null) {
            batteries = batteryRepository.findByBatchId(batchId, Pageable.unpaged()).getContent();
        } else {
            batteries = batteryRepository.findAll();
        }

        StringBuilder csv = new StringBuilder();
        csv.append("编号,型号,来源,批次,额定容量,外观,状态,入库时间\n");

        for (BatteryPack bat : batteries) {
            csv.append(bat.getCode()).append(",")
               .append(bat.getModel() != null ? bat.getModel() : "").append(",")
               .append(bat.getSource() != null ? bat.getSource() : "").append(",")
               .append(bat.getBatch() != null ? bat.getBatch().getName() : "").append(",")
               .append(bat.getRatedCapacityAh() != null ? bat.getRatedCapacityAh() : "").append(",")
               .append(bat.getAppearance() != null ? bat.getAppearance() : "").append(",")
               .append(bat.getStatus()).append(",")
               .append(bat.getCreatedAt()).append("\n");
        }

        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }
}
