package com.battery.passport.api;

import com.battery.passport.common.ApiResponse;
import com.battery.passport.domain.audit.LifecycleEvent;
import com.battery.passport.service.AuditService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/battery/{batteryId}")
    public ApiResponse<List<Map<String, Object>>> getByBatteryId(@PathVariable Long batteryId) {
        List<Map<String, Object>> events = auditService.getByBatteryId(batteryId).stream()
                .map(e -> Map.<String, Object>of(
                        "id", e.getId(),
                        "eventType", e.getEventType().name(),
                        "payload", e.getPayload() != null ? e.getPayload() : "",
                        "operator", e.getOperator() != null ? e.getOperator() : "",
                        "createdAt", e.getCreatedAt().toString()
                ))
                .toList();
        return ApiResponse.ok(events);
    }

    @GetMapping("/battery/{batteryId}/page")
    public ApiResponse<Page<LifecycleEvent>> getByBatteryIdPaged(
            @PathVariable Long batteryId, Pageable pageable) {
        return ApiResponse.ok(auditService.getByBatteryId(batteryId, pageable));
    }
}
