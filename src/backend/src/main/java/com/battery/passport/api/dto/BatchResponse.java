package com.battery.passport.api.dto;

import com.battery.passport.domain.batch.Batch;
import java.time.Instant;

public record BatchResponse(
        Long id,
        String name,
        String source,
        String riskTag,
        boolean frozen,
        String frozenReason,
        Instant createdAt
) {
    public static BatchResponse from(Batch batch) {
        return new BatchResponse(
                batch.getId(),
                batch.getName(),
                batch.getSource(),
                batch.getRiskTag(),
                batch.isFrozen(),
                batch.getFrozenReason(),
                batch.getCreatedAt()
        );
    }
}
