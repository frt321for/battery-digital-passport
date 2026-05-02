package com.battery.passport.service;

import com.battery.passport.domain.audit.EventType;
import com.battery.passport.domain.battery.BatteryPack;
import com.battery.passport.domain.battery.BatteryStatus;
import com.battery.passport.domain.batch.Batch;
import com.battery.passport.domain.scoring.RiskLevel;
import com.battery.passport.domain.scoring.ScoringRecord;
import com.battery.passport.domain.telemetry.TelemetryEvent;
import com.battery.passport.repository.BatteryPackRepository;
import com.battery.passport.repository.ScoringRecordRepository;
import com.battery.passport.repository.TelemetryEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BatchFreezeService {

    private static final Logger log = LoggerFactory.getLogger(BatchFreezeService.class);
    private static final double TEMP_THRESHOLD = 50.0;

    private final BatteryPackRepository batteryRepository;
    private final TelemetryEventRepository telemetryRepository;
    private final ScoringRecordRepository scoringRepository;
    private final BatchService batchService;
    private final AuditService auditService;

    public BatchFreezeService(BatteryPackRepository batteryRepository,
                              TelemetryEventRepository telemetryRepository,
                              ScoringRecordRepository scoringRepository,
                              BatchService batchService,
                              AuditService auditService) {
        this.batteryRepository = batteryRepository;
        this.telemetryRepository = telemetryRepository;
        this.scoringRepository = scoringRepository;
        this.batchService = batchService;
        this.auditService = auditService;
    }

    /**
     * 检查批次是否需要自动冻结
     * 当同批次有 2+ 块电池出现高温或高风险评分时建议冻结
     */
    public FreezeCheckResult checkBatch(Long batchId) {
        Batch batch = batchService.getById(batchId);
        if (batch.isFrozen()) {
            return FreezeCheckResult.alreadyFrozen(batch.getName());
        }

        List<BatteryPack> batteries = batteryRepository.findByBatchId(batchId,
                org.springframework.data.domain.Pageable.unpaged()).getContent();

        int anomalyCount = 0;
        StringBuilder reasons = new StringBuilder();

        for (BatteryPack battery : batteries) {
            // 检查最近遥测数据
            List<TelemetryEvent> recent = telemetryRepository
                    .findTop5ByBatteryIdOrderByRecordedAtDesc(battery.getId());

            for (TelemetryEvent event : recent) {
                if (event.getTemperature() != null && event.getTemperature() > TEMP_THRESHOLD) {
                    anomalyCount++;
                    reasons.append(String.format("电池 %s 温度 %.1f°C 超标; ",
                            battery.getCode(), event.getTemperature()));
                    break;
                }
            }

            // 检查高风险评分
            ScoringRecord latestScore = scoringRepository
                    .findFirstByBatteryIdOrderByCreatedAtDesc(battery.getId());
            if (latestScore != null && latestScore.getRiskLevel() == RiskLevel.CRITICAL) {
                anomalyCount++;
                reasons.append(String.format("电池 %s 评分为 CRITICAL; ", battery.getCode()));
            }
        }

        if (anomalyCount >= 2) {
            return FreezeCheckResult.shouldFreeze(batch.getName(), anomalyCount, reasons.toString());
        }

        return FreezeCheckResult.noAction(batch.getName(), anomalyCount);
    }

    /**
     * 执行批次冻结
     */
    public void executeFreeze(Long batchId, String reason) {
        batchService.freeze(batchId, reason);
        log.info("批次 {} 已冻结，原因: {}", batchId, reason);
    }

    public record FreezeCheckResult(
            String batchName,
            boolean shouldFreeze,
            boolean alreadyFrozen,
            int anomalyCount,
            String reason
    ) {
        static FreezeCheckResult alreadyFrozen(String name) {
            return new FreezeCheckResult(name, false, true, 0, "批次已冻结");
        }

        static FreezeCheckResult shouldFreeze(String name, int count, String reason) {
            return new FreezeCheckResult(name, true, false, count, reason);
        }

        static FreezeCheckResult noAction(String name, int count) {
            return new FreezeCheckResult(name, false, false, count, "未发现严重异常");
        }
    }
}
