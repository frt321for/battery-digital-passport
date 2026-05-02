package com.battery.passport.api;

import com.battery.passport.common.ApiResponse;
import com.battery.passport.service.TelemetryQualityService;
import com.battery.passport.service.TelemetryQualityService.QualityIssue;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/telemetry")
public class TelemetryQualityController {

    private final TelemetryQualityService qualityService;

    public TelemetryQualityController(TelemetryQualityService qualityService) {
        this.qualityService = qualityService;
    }

    @GetMapping("/quality/{batteryId}")
    public ApiResponse<List<QualityIssue>> checkQuality(@PathVariable Long batteryId) {
        return ApiResponse.ok(qualityService.checkQuality(batteryId));
    }
}
