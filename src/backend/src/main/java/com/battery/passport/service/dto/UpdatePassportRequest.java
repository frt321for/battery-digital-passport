package com.battery.passport.service.dto;

import jakarta.validation.constraints.Size;

public record UpdatePassportRequest(
        @Size(max = 128) String externalRef,
        @Size(max = 64) String changedBy,
        @Size(max = 512) String reason
) {}
