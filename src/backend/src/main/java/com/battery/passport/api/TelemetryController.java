package com.battery.passport.api;

import com.battery.passport.common.ApiResponse;
import com.battery.passport.domain.telemetry.DeviceShadow;
import com.battery.passport.domain.telemetry.TelemetryEvent;
import com.battery.passport.service.DeviceShadowService;
import com.battery.passport.service.TelemetryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/telemetry")
public class TelemetryController {

    private final TelemetryService telemetryService;
    private final Optional<DeviceShadowService> shadowService;

    public TelemetryController(TelemetryService telemetryService,
                               @Autowired(required = false) Optional<DeviceShadowService> shadowService) {
        this.telemetryService = telemetryService;
        this.shadowService = shadowService;
    }

    @GetMapping("/battery/{batteryId}/recent")
    public ApiResponse<List<TelemetryEvent>> getRecent(@PathVariable Long batteryId) {
        return ApiResponse.ok(telemetryService.getRecent(batteryId));
    }

    @GetMapping("/battery/{batteryId}")
    public ApiResponse<Page<TelemetryEvent>> getByTimeRange(
            @PathVariable Long batteryId,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            Pageable pageable) {
        if (from != null && to != null) {
            return ApiResponse.ok(telemetryService.getByTimeRange(batteryId, from, to, pageable));
        }
        return ApiResponse.ok(telemetryService.getByBatteryId(batteryId, pageable));
    }

    @GetMapping("/shadow/{batteryId}")
    public ApiResponse<DeviceShadow> getShadow(@PathVariable Long batteryId) {
        return shadowService
                .map(s -> ApiResponse.ok(s.get(batteryId)))
                .orElse(ApiResponse.ok(DeviceShadow.empty(batteryId)));
    }
}
