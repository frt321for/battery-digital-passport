package com.battery.passport.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateBatteryRequest(
        @NotBlank @Size(max = 64) String code,
        @Size(max = 128) String qrCode,
        @Size(max = 128) String source,
        @NotNull Long batchId,
        @Size(max = 64) String model,
        Double ratedCapacityAh,
        @Size(max = 64) String appearance
) {}
