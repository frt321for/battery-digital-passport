package com.battery.passport.service;

import com.battery.passport.domain.telemetry.TelemetryEvent;
import com.battery.passport.repository.TelemetryEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class TelemetryQualityService {

    private static final Logger log = LoggerFactory.getLogger(TelemetryQualityService.class);
    private static final double TEMP_MAX = 80.0;
    private static final double TEMP_MIN = -20.0;
    private static final double VOLT_MAX = 4.5;
    private static final double VOLT_MIN = 2.0;

    private final TelemetryEventRepository telemetryRepository;

    public TelemetryQualityService(TelemetryEventRepository telemetryRepository) {
        this.telemetryRepository = telemetryRepository;
    }

    public List<QualityIssue> checkQuality(Long batteryId) {
        List<TelemetryEvent> events = telemetryRepository
                .findTop50ByBatteryIdOrderByRecordedAtDesc(batteryId);

        List<QualityIssue> issues = new ArrayList<>();

        for (int i = 0; i < events.size(); i++) {
            TelemetryEvent curr = events.get(i);

            // 时间倒流检查
            if (i > 0) {
                TelemetryEvent prev = events.get(i - 1);
                if (curr.getRecordedAt().isBefore(prev.getRecordedAt())) {
                    issues.add(new QualityIssue("TIME_REVERSAL",
                            "时间倒流: " + curr.getRecordedAt() + " < " + prev.getRecordedAt(),
                            curr.getId()));
                }
            }

            // 异常值检查
            if (curr.getTemperature() != null) {
                if (curr.getTemperature() > TEMP_MAX) {
                    issues.add(new QualityIssue("TEMP_ABNORMAL",
                            "温度异常高: " + curr.getTemperature() + "°C", curr.getId()));
                }
                if (curr.getTemperature() < TEMP_MIN) {
                    issues.add(new QualityIssue("TEMP_ABNORMAL",
                            "温度异常低: " + curr.getTemperature() + "°C", curr.getId()));
                }
            }

            if (curr.getVoltage() != null) {
                if (curr.getVoltage() > VOLT_MAX) {
                    issues.add(new QualityIssue("VOLT_ABNORMAL",
                            "电压异常高: " + curr.getVoltage() + "V", curr.getId()));
                }
                if (curr.getVoltage() < VOLT_MIN) {
                    issues.add(new QualityIssue("VOLT_ABNORMAL",
                            "电压异常低: " + curr.getVoltage() + "V", curr.getId()));
                }
            }

            // 重复上报检查
            if (i > 0) {
                TelemetryEvent prev = events.get(i - 1);
                if (curr.getVoltage() != null && prev.getVoltage() != null
                        && curr.getTemperature() != null && prev.getTemperature() != null
                        && Math.abs(curr.getVoltage() - prev.getVoltage()) < 0.001
                        && Math.abs(curr.getTemperature() - prev.getTemperature()) < 0.01
                        && curr.getRecordedAt().minusSeconds(5).isBefore(prev.getRecordedAt())) {
                    issues.add(new QualityIssue("DUPLICATE",
                            "疑似重复上报", curr.getId()));
                }
            }
        }

        log.info("数据质量检查: batteryId={}, issues={}", batteryId, issues.size());
        return issues;
    }

    public record QualityIssue(String type, String description, Long eventId) {}
}
