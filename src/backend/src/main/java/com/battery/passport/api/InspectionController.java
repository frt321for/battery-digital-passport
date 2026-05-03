package com.battery.passport.api;

import com.battery.passport.common.ApiResponse;
import com.battery.passport.domain.battery.InspectionRecord;
import com.battery.passport.service.InspectionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inspections")
public class InspectionController {

    private final InspectionService inspectionService;

    public InspectionController(InspectionService inspectionService) {
        this.inspectionService = inspectionService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('INSPECTOR','ADMIN')")
    public ApiResponse<InspectionRecord> create(@RequestBody Map<String, Object> body) {
        Long batteryId = Long.valueOf(body.get("batteryId").toString());
        String inspector = (String) body.getOrDefault("inspector", "");
        String inspectionType = (String) body.getOrDefault("inspectionType", "人工检测");
        String items = (String) body.getOrDefault("items", "");
        String conclusion = (String) body.getOrDefault("conclusion", "");
        String attachments = (String) body.getOrDefault("attachments", "");
        boolean needsRetest = Boolean.TRUE.equals(body.get("needsRetest"));

        return ApiResponse.ok(inspectionService.create(batteryId, inspector, inspectionType,
                items, conclusion, attachments, needsRetest));
    }

    @GetMapping("/battery/{batteryId}")
    public ApiResponse<List<InspectionRecord>> getByBatteryId(@PathVariable Long batteryId) {
        return ApiResponse.ok(inspectionService.getByBatteryId(batteryId));
    }
}
