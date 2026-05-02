package com.battery.passport.service;

import com.battery.passport.domain.audit.LifecycleEvent;
import com.battery.passport.domain.battery.BatteryPack;
import com.battery.passport.domain.scoring.*;
import com.battery.passport.domain.telemetry.TelemetryEvent;
import com.battery.passport.repository.BatteryPackRepository;
import com.battery.passport.repository.ScoringRecordRepository;
import com.battery.passport.repository.ScoringRuleRepository;
import com.battery.passport.repository.TelemetryEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScoringServiceTest {

    @Mock private ScoringRuleRepository ruleRepository;
    @Mock private ScoringRecordRepository recordRepository;
    @Mock private BatteryPackRepository batteryRepository;
    @Mock private TelemetryEventRepository telemetryRepository;
    @Mock private AuditService auditService;
    @Mock private ObjectMapper objectMapper;

    @InjectMocks
    private ScoringService scoringService;

    @Test
    void score_shouldReturnResaleWhenNoRulesMatch() throws Exception {
        BatteryPack battery = new BatteryPack();
        battery.setId(1L);
        battery.setCode("BAT-001");

        TelemetryEvent event = new TelemetryEvent();
        event.setTemperature(25.0);
        event.setVoltage(3.5);

        when(batteryRepository.findById(1L)).thenReturn(Optional.of(battery));
        when(telemetryRepository.findTop50ByBatteryIdOrderByRecordedAtDesc(1L)).thenReturn(List.of(event));
        when(ruleRepository.findByEnabledTrue()).thenReturn(List.of());
        when(recordRepository.save(any(ScoringRecord.class))).thenAnswer(inv -> inv.getArgument(0));
        when(auditService.record(any(), any(), any(), any())).thenReturn(new LifecycleEvent());

        ScoringRecord result = scoringService.score(1L);

        assertEquals(ScoringConclusion.RESALE, result.getConclusion());
        assertEquals(RiskLevel.LOW, result.getRiskLevel());
    }

    @Test
    void score_shouldHitRuleWhenConditionMet() throws Exception {
        BatteryPack battery = new BatteryPack();
        battery.setId(1L);
        battery.setCode("BAT-001");

        TelemetryEvent event = new TelemetryEvent();
        event.setTemperature(55.0);
        event.setVoltage(3.5);

        ScoringRule rule = new ScoringRule();
        rule.setId(1L);
        rule.setName("高温规则");
        rule.setConditionExpr("{\"field\":\"temperature\",\"op\":\">\",\"value\":50}");
        rule.setRiskLevel(RiskLevel.HIGH);
        rule.setConclusion("REPAIR");

        when(batteryRepository.findById(1L)).thenReturn(Optional.of(battery));
        when(telemetryRepository.findTop50ByBatteryIdOrderByRecordedAtDesc(1L)).thenReturn(List.of(event));
        when(ruleRepository.findByEnabledTrue()).thenReturn(List.of(rule));
        when(recordRepository.save(any(ScoringRecord.class))).thenAnswer(inv -> inv.getArgument(0));
        when(auditService.record(any(), any(), any(), any())).thenReturn(new LifecycleEvent());
        when(objectMapper.readTree(any(String.class))).thenReturn(
                new ObjectMapper().readTree("{\"field\":\"temperature\",\"op\":\">\",\"value\":50}"));
        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        ScoringRecord result = scoringService.score(1L);

        assertEquals(ScoringConclusion.CASCADE, result.getConclusion());
        assertNotNull(result.getHitRules());
    }

    @Test
    void override_shouldUpdateConclusionAndRecordAudit() {
        ScoringRecord record = new ScoringRecord();
        record.setId(1L);
        record.setBattery(new BatteryPack());
        record.setConclusion(ScoringConclusion.REPAIR);

        when(recordRepository.findById(1L)).thenReturn(Optional.of(record));
        when(recordRepository.save(any(ScoringRecord.class))).thenAnswer(inv -> inv.getArgument(0));
        when(auditService.record(any(), any(), any(), any())).thenReturn(new LifecycleEvent());

        ScoringRecord result = scoringService.override(1L, ScoringConclusion.RESALE, "复测通过", "质检员A");

        assertTrue(result.isOverridden());
        assertEquals(ScoringConclusion.RESALE, result.getConclusion());
        assertEquals("质检员A", result.getOverriddenBy());
    }
}
