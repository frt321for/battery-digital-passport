package com.battery.passport.api;

import com.battery.passport.common.ApiResponse;
import com.battery.passport.service.BatchFreezeService;
import com.battery.passport.service.BatchFreezeService.FreezeCheckResult;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/batches")
public class BatchFreezeController {

    private final BatchFreezeService freezeService;

    public BatchFreezeController(BatchFreezeService freezeService) {
        this.freezeService = freezeService;
    }

    @GetMapping("/{batchId}/freeze-check")
    public ApiResponse<FreezeCheckResult> checkFreeze(@PathVariable Long batchId) {
        return ApiResponse.ok(freezeService.checkBatch(batchId));
    }

    @PostMapping("/{batchId}/auto-freeze")
    @PreAuthorize("hasAnyRole('SUPERVISOR','ADMIN')")
    public ApiResponse<Void> autoFreeze(@PathVariable Long batchId) {
        FreezeCheckResult result = freezeService.checkBatch(batchId);
        if (result.shouldFreeze()) {
            freezeService.executeFreeze(batchId, result.reason());
            return ApiResponse.ok(null);
        }
        return ApiResponse.ok(null);
    }
}
