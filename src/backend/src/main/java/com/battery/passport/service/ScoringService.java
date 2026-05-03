package com.battery.passport.service;

import com.battery.passport.domain.audit.EventType;
import com.battery.passport.domain.battery.BatteryPack;
import com.battery.passport.domain.battery.BatteryStatus;
import com.battery.passport.domain.scoring.*;
import com.battery.passport.domain.telemetry.TelemetryEvent;
import com.battery.passport.repository.BatteryPackRepository;
import com.battery.passport.repository.ScoringRecordRepository;
import com.battery.passport.repository.ScoringRuleRepository;
import com.battery.passport.repository.TelemetryEventRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ScoringService {

    private static final Logger log = LoggerFactory.getLogger(ScoringService.class);

    private final ScoringRuleRepository ruleRepository;
    private final ScoringRecordRepository recordRepository;
    private final BatteryPackRepository batteryRepository;
    private final TelemetryEventRepository telemetryRepository;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public ScoringService(ScoringRuleRepository ruleRepository,
                          ScoringRecordRepository recordRepository,
                          BatteryPackRepository batteryRepository,
                          TelemetryEventRepository telemetryRepository,
                          AuditService auditService,
                          ObjectMapper objectMapper) {
        this.ruleRepository = ruleRepository;
        this.recordRepository = recordRepository;
        this.batteryRepository = batteryRepository;
        this.telemetryRepository = telemetryRepository;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    public ScoringRecord score(Long batteryId) {
        BatteryPack battery = batteryRepository.findById(batteryId)
                .orElseThrow(() -> new EntityNotFoundException("电池包不存在: " + batteryId));

        BatteryStatus status = battery.getStatus();
        if (status != BatteryStatus.INSPECTED && status != BatteryStatus.ADMITTED
                && status != BatteryStatus.PENDING_SCORING && status != BatteryStatus.PENDING_REVIEW) {
            throw new IllegalStateException("电池状态为 " + status + "，不满足评分前置条件（需已入库/已检测/待评分/待复核）");
        }

        List<TelemetryEvent> recentTelemetry = telemetryRepository
                .findTop50ByBatteryIdOrderByRecordedAtDesc(batteryId);

        List<ScoringRule> rules = ruleRepository.findByEnabledTrue();
        List<String> hitRuleIds = new ArrayList<>();
        RiskLevel maxRisk = RiskLevel.LOW;

        // 构建输入摘要
        Map<String, Object> inputSummary = new HashMap<>();
        inputSummary.put("batteryCode", battery.getCode());
        inputSummary.put("model", battery.getModel() != null ? battery.getModel() : "");
        inputSummary.put("telemetryCount", recentTelemetry.size());
        if (!recentTelemetry.isEmpty()) {
            inputSummary.put("lastTemp", recentTelemetry.get(0).getTemperature());
            inputSummary.put("lastVoltage", recentTelemetry.get(0).getVoltage());
        }

        // 评估规则
        for (ScoringRule rule : rules) {
            try {
                if (evaluateRule(rule, recentTelemetry)) {
                    hitRuleIds.add(String.valueOf(rule.getId()));
                    if (rule.getRiskLevel().ordinal() > maxRisk.ordinal()) {
                        maxRisk = rule.getRiskLevel();
                    }
                }
            } catch (Exception e) {
                log.warn("规则评估失败: ruleId={}, error={}", rule.getId(), e.getMessage());
            }
        }

        // 确定结论
        ScoringConclusion conclusion = determineConclusion(maxRisk, hitRuleIds.isEmpty());

        // 创建评分记录
        ScoringRecord record = new ScoringRecord();
        record.setBattery(battery);
        record.setRuleVersion(rules.isEmpty() ? 1 : rules.get(0).getVersion());
        record.setConclusion(conclusion);
        record.setRiskLevel(maxRisk);
        record.setHitRules(String.join(",", hitRuleIds));
        try {
            record.setInputSummary(objectMapper.writeValueAsString(inputSummary));
        } catch (Exception e) {
            record.setInputSummary("{}");
        }

        ScoringRecord saved = recordRepository.save(record);

        // 记录审计事件
        auditService.record(battery, EventType.SCORE_CALCULATED,
                String.format("评分完成: 结论=%s, 风险=%s, 命中规则=%d", conclusion, maxRisk, hitRuleIds.size()),
                "system");

        return saved;
    }

    public ScoringRecord override(Long recordId, ScoringConclusion newConclusion, String reason, String operator) {
        ScoringRecord record = recordRepository.findById(recordId)
                .orElseThrow(() -> new EntityNotFoundException("评分记录不存在: " + recordId));

        record.setOverridden(true);
        record.setOverrideReason(reason);
        record.setOverriddenBy(operator);
        record.setConclusion(newConclusion);

        ScoringRecord saved = recordRepository.save(record);

        auditService.record(record.getBattery(), EventType.SCORE_OVERRIDDEN,
                String.format("评分覆盖: %s -> %s, 原因: %s", record.getConclusion(), newConclusion, reason),
                operator);

        return saved;
    }

    @Transactional(readOnly = true)
    public List<ScoringRecord> getByBatteryId(Long batteryId) {
        return recordRepository.findByBatteryIdOrderByCreatedAtDesc(batteryId);
    }

    @Transactional(readOnly = true)
    public ScoringRecord getLatest(Long batteryId) {
        return recordRepository.findFirstByBatteryIdOrderByCreatedAtDesc(batteryId);
    }

    // Rule management
    public ScoringRule createRule(ScoringRule rule) {
        return ruleRepository.save(rule);
    }

    @Transactional(readOnly = true)
    public List<ScoringRule> listRules() {
        return ruleRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<ScoringRule> listEnabledRules() {
        return ruleRepository.findByEnabledTrue();
    }

    public ScoringRule toggleRule(Long ruleId, boolean enabled) {
        ScoringRule rule = ruleRepository.findById(ruleId)
                .orElseThrow(() -> new EntityNotFoundException("规则不存在: " + ruleId));
        rule.setEnabled(enabled);
        return ruleRepository.save(rule);
    }

    private boolean evaluateRule(ScoringRule rule, List<TelemetryEvent> telemetry) {
        if (telemetry.isEmpty()) return false;

        try {
            JsonNode condition = objectMapper.readTree(rule.getConditionExpr());
            String field = condition.get("field").asText();
            String op = condition.get("op").asText();
            double value = condition.get("value").asDouble();

            TelemetryEvent latest = telemetry.get(0);
            Double actual = switch (field) {
                case "temperature" -> latest.getTemperature();
                case "voltage" -> latest.getVoltage();
                case "cycleCount" -> latest.getCycleCount() != null ? latest.getCycleCount().doubleValue() : null;
                default -> null;
            };

            if (actual == null) return false;

            return switch (op) {
                case ">" -> actual > value;
                case "<" -> actual < value;
                case ">=" -> actual >= value;
                case "<=" -> actual <= value;
                case "==" -> Math.abs(actual - value) < 0.001;
                default -> false;
            };
        } catch (Exception e) {
            log.warn("规则条件解析失败: {}", rule.getConditionExpr(), e);
            return false;
        }
    }

    private ScoringConclusion determineConclusion(RiskLevel maxRisk, boolean noHits) {
        if (noHits) return ScoringConclusion.RESALE;
        return switch (maxRisk) {
            case LOW -> ScoringConclusion.RESALE;
            case MEDIUM -> ScoringConclusion.REPAIR;
            case HIGH -> ScoringConclusion.CASCADE;
            case CRITICAL -> ScoringConclusion.SCRAP;
        };
    }
}
