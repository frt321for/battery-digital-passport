package com.battery.passport.domain.telemetry;

import java.time.Instant;

public record DeviceShadow(
        Long batteryId,
        String batteryCode,
        Double lastVoltage,
        Double lastTemperature,
        Integer lastCycleCount,
        String lastAlarmCode,
        Instant lastHeartbeat,
        String riskLevel
) {
    public static DeviceShadow empty(Long batteryId) {
        return new DeviceShadow(batteryId, null, null, null, null, null, null, "UNKNOWN");
    }
}
