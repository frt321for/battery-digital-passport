package com.battery.passport.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateBatchRequest(
        @NotBlank @Size(max = 64) String name,
        @Size(max = 128) String source,
        @Size(max = 32) String riskTag
) {}
