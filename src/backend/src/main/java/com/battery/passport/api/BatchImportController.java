package com.battery.passport.api;

import com.battery.passport.common.ApiResponse;
import com.battery.passport.service.BatchImportService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/batches")
public class BatchImportController {

    private final BatchImportService batchImportService;

    public BatchImportController(BatchImportService batchImportService) {
        this.batchImportService = batchImportService;
    }

    @PreAuthorize("hasAnyRole('OPERATOR','ADMIN')")
    @PostMapping("/{batchId}/import")
    public ApiResponse<Map<String, Object>> importBatteries(
            @PathVariable Long batchId,
            @RequestBody List<Map<String, String>> rows) {
        return ApiResponse.ok(batchImportService.importBatteries(batchId, rows));
    }
}
