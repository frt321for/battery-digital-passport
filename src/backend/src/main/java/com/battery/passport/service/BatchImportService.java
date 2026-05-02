package com.battery.passport.service;

import com.battery.passport.domain.battery.BatteryPack;
import com.battery.passport.domain.battery.BatteryStatus;
import com.battery.passport.domain.batch.Batch;
import com.battery.passport.repository.BatteryPackRepository;
import com.battery.passport.repository.BatchRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class BatchImportService {

    private static final Logger log = LoggerFactory.getLogger(BatchImportService.class);

    private final BatteryPackRepository batteryRepository;
    private final BatchRepository batchRepository;
    private final PassportService passportService;
    private final AuditService auditService;

    public BatchImportService(BatteryPackRepository batteryRepository,
                              BatchRepository batchRepository,
                              PassportService passportService,
                              AuditService auditService) {
        this.batteryRepository = batteryRepository;
        this.batchRepository = batchRepository;
        this.passportService = passportService;
        this.auditService = auditService;
    }

    public Map<String, Object> importBatteries(Long batchId, List<Map<String, String>> rows) {
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new EntityNotFoundException("批次不存在: " + batchId));

        if (batch.isFrozen()) {
            throw new IllegalStateException("批次已冻结，无法导入");
        }

        List<String> errors = new ArrayList<>();
        int successCount = 0;

        for (int i = 0; i < rows.size(); i++) {
            Map<String, String> row = rows.get(i);
            String code = row.get("code");
            if (code == null || code.isBlank()) {
                errors.add("第 " + (i + 1) + " 行: 编号不能为空");
                continue;
            }

            if (batteryRepository.findByCode(code).isPresent()) {
                errors.add("第 " + (i + 1) + " 行: 编号 " + code + " 已存在");
                continue;
            }

            BatteryPack battery = new BatteryPack();
            battery.setCode(code);
            battery.setQrCode(row.get("qrCode"));
            battery.setSource(row.get("source"));
            battery.setBatch(batch);
            battery.setModel(row.get("model"));
            battery.setAppearance(row.get("appearance"));
            battery.setStatus(BatteryStatus.ADMITTED);
            battery.setAdmittedAt(Instant.now());

            if (row.containsKey("ratedCapacityAh")) {
                try {
                    battery.setRatedCapacityAh(Double.parseDouble(row.get("ratedCapacityAh")));
                } catch (NumberFormatException e) {
                    errors.add("第 " + (i + 1) + " 行: 额定容量格式错误");
                    continue;
                }
            }

            BatteryPack saved = batteryRepository.save(battery);
            passportService.createForBattery(saved);
            successCount++;
        }

        log.info("批次 {} 批量导入: 成功={}, 失败={}", batch.getName(), successCount, errors.size());

        return Map.of(
                "successCount", successCount,
                "errorCount", errors.size(),
                "errors", errors
        );
    }
}
