package com.battery.passport.api;

import com.battery.passport.common.ApiResponse;
import com.battery.passport.domain.scoring.ScoringRecord;
import com.battery.passport.service.ScoringHistoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/scoring")
public class ScoringHistoryController {

    private final ScoringHistoryService historyService;

    public ScoringHistoryController(ScoringHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("/record/{recordId}/with-rules")
    public ApiResponse<Map<String, Object>> getWithRules(@PathVariable Long recordId) {
        return ApiResponse.ok(historyService.getScoringWithRules(recordId));
    }

    @GetMapping("/battery/{batteryId}/history")
    public ApiResponse<List<ScoringRecord>> getHistory(@PathVariable Long batteryId) {
        return ApiResponse.ok(historyService.getHistory(batteryId));
    }
}
