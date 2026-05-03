package com.battery.passport.api;

import com.battery.passport.common.ApiResponse;
import com.battery.passport.domain.scoring.ScoringConclusion;
import com.battery.passport.domain.scoring.ScoringRecord;
import com.battery.passport.domain.scoring.ScoringRule;
import com.battery.passport.service.ScoringService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/scoring")
public class ScoringController {

    private final ScoringService scoringService;

    public ScoringController(ScoringService scoringService) {
        this.scoringService = scoringService;
    }

    @PostMapping("/battery/{batteryId}/score")
    @PreAuthorize("hasAnyRole('INSPECTOR','SUPERVISOR','ADMIN')")
    public ApiResponse<ScoringRecord> score(@PathVariable Long batteryId) {
        return ApiResponse.ok(scoringService.score(batteryId));
    }

    @GetMapping("/battery/{batteryId}")
    public ApiResponse<List<ScoringRecord>> getByBatteryId(@PathVariable Long batteryId) {
        return ApiResponse.ok(scoringService.getByBatteryId(batteryId));
    }

    @GetMapping("/battery/{batteryId}/latest")
    public ApiResponse<ScoringRecord> getLatest(@PathVariable Long batteryId) {
        ScoringRecord record = scoringService.getLatest(batteryId);
        return record != null ? ApiResponse.ok(record) : ApiResponse.ok(null);
    }

    @PostMapping("/record/{recordId}/override")
    @PreAuthorize("hasAnyRole('SUPERVISOR','ADMIN')")
    public ApiResponse<ScoringRecord> override(
            @PathVariable Long recordId,
            @RequestBody Map<String, String> body) {
        ScoringConclusion conclusion = ScoringConclusion.valueOf(body.get("conclusion"));
        String reason = body.getOrDefault("reason", "");
        String operator = body.getOrDefault("operator", "system");
        return ApiResponse.ok(scoringService.override(recordId, conclusion, reason, operator));
    }

    @GetMapping("/rules")
    public ApiResponse<List<ScoringRule>> listRules() {
        return ApiResponse.ok(scoringService.listRules());
    }

    @PostMapping("/rules")
    @PreAuthorize("hasAnyRole('SUPERVISOR','ADMIN')")
    public ApiResponse<ScoringRule> createRule(@Valid @RequestBody ScoringRule rule) {
        return ApiResponse.ok(scoringService.createRule(rule));
    }

    @PutMapping("/rules/{ruleId}/toggle")
    @PreAuthorize("hasAnyRole('SUPERVISOR','ADMIN')")
    public ApiResponse<ScoringRule> toggleRule(
            @PathVariable Long ruleId,
            @RequestParam boolean enabled) {
        return ApiResponse.ok(scoringService.toggleRule(ruleId, enabled));
    }
}
