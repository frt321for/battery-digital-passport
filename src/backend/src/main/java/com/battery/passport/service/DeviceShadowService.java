package com.battery.passport.service;

import com.battery.passport.domain.telemetry.DeviceShadow;
import com.battery.passport.domain.telemetry.TelemetryEvent;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@ConditionalOnBean(RedisTemplate.class)
public class DeviceShadowService {

    private static final String KEY_PREFIX = "shadow:battery:";
    private static final long TTL_HOURS = 24;

    private final RedisTemplate<String, Object> redis;

    public DeviceShadowService(RedisTemplate<String, Object> redis) {
        this.redis = redis;
    }

    public void updateFromTelemetry(TelemetryEvent event) {
        String key = KEY_PREFIX + event.getBatteryId();
        Map<String, Object> shadow = Map.of(
                "batteryId", event.getBatteryId(),
                "batteryCode", event.getBatteryCode() != null ? event.getBatteryCode() : "",
                "lastVoltage", event.getVoltage() != null ? event.getVoltage() : 0.0,
                "lastTemperature", event.getTemperature() != null ? event.getTemperature() : 0.0,
                "lastCycleCount", event.getCycleCount() != null ? event.getCycleCount() : 0,
                "lastAlarmCode", event.getAlarmCode() != null ? event.getAlarmCode() : "",
                "lastHeartbeat", Instant.now().toString(),
                "riskLevel", calculateRiskLevel(event)
        );
        redis.opsForHash().putAll(key, shadow);
        redis.expire(key, TTL_HOURS, TimeUnit.HOURS);
    }

    @SuppressWarnings("unchecked")
    public DeviceShadow get(Long batteryId) {
        String key = KEY_PREFIX + batteryId;
        Map<Object, Object> entries = redis.opsForHash().entries(key);
        if (entries.isEmpty()) {
            return DeviceShadow.empty(batteryId);
        }
        return new DeviceShadow(
                batteryId,
                (String) entries.getOrDefault("batteryCode", ""),
                parseDouble(entries.get("lastVoltage")),
                parseDouble(entries.get("lastTemperature")),
                parseInt(entries.get("lastCycleCount")),
                (String) entries.getOrDefault("lastAlarmCode", ""),
                parseInstant((String) entries.get("lastHeartbeat")),
                (String) entries.getOrDefault("riskLevel", "UNKNOWN")
        );
    }

    private String calculateRiskLevel(TelemetryEvent event) {
        if (event.getTemperature() != null && event.getTemperature() > 55) return "HIGH";
        if (event.getTemperature() != null && event.getTemperature() > 45) return "MEDIUM";
        if (event.getVoltage() != null && event.getVoltage() < 2.8) return "HIGH";
        if (event.getAlarmCode() != null && !event.getAlarmCode().isEmpty()) return "MEDIUM";
        return "LOW";
    }

    private Double parseDouble(Object val) {
        if (val == null) return null;
        if (val instanceof Number) return ((Number) val).doubleValue();
        try { return Double.parseDouble(val.toString()); } catch (Exception e) { return null; }
    }

    private Integer parseInt(Object val) {
        if (val == null) return null;
        if (val instanceof Number) return ((Number) val).intValue();
        try { return Integer.parseInt(val.toString()); } catch (Exception e) { return null; }
    }

    private Instant parseInstant(String val) {
        if (val == null || val.isEmpty()) return null;
        try { return Instant.parse(val); } catch (Exception e) { return null; }
    }
}
