package com.battery.passport.api.dto;

import com.battery.passport.domain.passport.DigitalPassport;
import java.time.Instant;

public record PassportResponse(
        Long id,
        Long batteryId,
        String passportNo,
        int version,
        String status,
        String externalRef,
        Instant createdAt
) {
    public static PassportResponse from(DigitalPassport passport) {
        return new PassportResponse(
                passport.getId(),
                passport.getBattery().getId(),
                passport.getPassportNo(),
                passport.getVersion(),
                passport.getStatus().name(),
                passport.getExternalRef(),
                passport.getCreatedAt()
        );
    }
}
