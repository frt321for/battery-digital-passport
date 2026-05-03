package com.battery.passport.api;

import com.battery.passport.common.ApiResponse;
import com.battery.passport.service.ExportService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    private final ExportService exportService;

    public ExportController(ExportService exportService) {
        this.exportService = exportService;
    }

    @GetMapping("/battery/{batteryId}/archive")
    @PreAuthorize("hasAnyRole('SALES','SUPERVISOR','AUDITOR','ADMIN')")
    public ApiResponse<Map<String, Object>> getArchive(@PathVariable Long batteryId) {
        return ApiResponse.ok(exportService.generateExportArchive(batteryId));
    }
}
