package com.battery.passport.api.dto;

import com.battery.passport.domain.battery.BatteryPack;
import java.time.Instant;

public record BatteryResponse(
        Long id,
        String code,
        String qrCode,
        String source,
        Long batchId,
        String batchName,
        String model,
        Double ratedCapacityAh,
        String appearance,
        String status,
        Instant admittedAt,
        Instant createdAt
) {
    public static BatteryResponse from(BatteryPack battery) {
        return new BatteryResponse(
                battery.getId(),
                battery.getCode(),
                battery.getQrCode(),
                battery.getSource(),
                battery.getBatch() != null ? battery.getBatch().getId() : null,
                battery.getBatch() != null ? battery.getBatch().getName() : null,
                battery.getModel(),
                battery.getRatedCapacityAh(),
                battery.getAppearance(),
                battery.getStatus().name(),
                battery.getAdmittedAt(),
                battery.getCreatedAt()
        );
    }
}
