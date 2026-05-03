package com.battery.passport.api;

import com.battery.passport.common.ApiResponse;
import com.battery.passport.domain.audit.AiReport;
import com.battery.passport.domain.battery.BatteryPack;
import com.battery.passport.domain.scoring.ScoringRecord;
import com.battery.passport.domain.workorder.WorkOrder;
import com.battery.passport.repository.AiReportRepository;
import com.battery.passport.service.AiService;
import com.battery.passport.service.BatteryService;
import com.battery.passport.service.ExportService;
import com.battery.passport.service.ScoringService;
import com.battery.passport.service.WorkOrderService;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;
    private final BatteryService batteryService;
    private final ScoringService scoringService;
    private final WorkOrderService workOrderService;
    private final ExportService exportService;
    private final AiReportRepository aiReportRepository;

    public AiController(AiService aiService, BatteryService batteryService,
                        ScoringService scoringService, WorkOrderService workOrderService,
                        ExportService exportService, AiReportRepository aiReportRepository) {
        this.aiService = aiService;
        this.batteryService = batteryService;
        this.scoringService = scoringService;
        this.workOrderService = workOrderService;
        this.exportService = exportService;
        this.aiReportRepository = aiReportRepository;
    }

    @GetMapping("/explain-scoring/{batteryId}")
    public ApiResponse<Map<String, String>> explainScoring(@PathVariable Long batteryId) {
        BatteryPack battery = batteryService.getById(batteryId);
        ScoringRecord record = scoringService.getLatest(batteryId);
        String explanation = aiService.explainScoring(record, battery);
        return ApiResponse.ok(Map.of("explanation", explanation));
    }

    @GetMapping("/suggest-repair/{batteryId}")
    public ApiResponse<Map<String, String>> suggestRepair(@PathVariable Long batteryId) {
        BatteryPack battery = batteryService.getById(batteryId);
        ScoringRecord record = scoringService.getLatest(batteryId);
        String suggestion = aiService.suggestRepair(battery, record);
        return ApiResponse.ok(Map.of("suggestion", suggestion));
    }

    @GetMapping("/export-report/{batteryId}")
    public ApiResponse<Map<String, String>> exportReport(@PathVariable Long batteryId) {
        BatteryPack battery = batteryService.getById(batteryId);
        ScoringRecord record = scoringService.getLatest(batteryId);
        var workOrders = workOrderService.getByBatteryId(batteryId, Pageable.unpaged()).getContent();
        var archive = exportService.generateExportArchive(batteryId);
        String passportNo = "";
        if (archive.containsKey("passport")) {
            @SuppressWarnings("unchecked")
            Map<String, Object> passport = (Map<String, Object>) archive.get("passport");
            passportNo = (String) passport.getOrDefault("passportNo", "");
        }
        String report = aiService.generateExportReport(battery, record, workOrders, passportNo);
        return ApiResponse.ok(Map.of("report", report));
    }

    @PostMapping("/archive-report")
    @PreAuthorize("hasAnyRole('SUPERVISOR','ADMIN')")
    public ApiResponse<Void> archiveReport(@RequestBody Map<String, Object> body) {
        Long batteryId = Long.valueOf(body.get("batteryId").toString());
        String reportType = (String) body.get("reportType");
        String content = (String) body.get("content");

        AiReport report = new AiReport();
        report.setBatteryId(batteryId);
        report.setReportType(reportType);
        report.setContent(content);
        aiReportRepository.save(report);

        return ApiResponse.ok(null);
    }
}
