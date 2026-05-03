package com.battery.passport.api;

import com.battery.passport.api.dto.BatteryResponse;
import com.battery.passport.common.ApiResponse;
import com.battery.passport.domain.battery.BatteryStatus;
import com.battery.passport.service.BatteryService;
import com.battery.passport.service.dto.CreateBatteryRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/batteries")
public class BatteryController {

    private final BatteryService batteryService;

    public BatteryController(BatteryService batteryService) {
        this.batteryService = batteryService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OPERATOR','ADMIN')")
    public ApiResponse<BatteryResponse> create(@Valid @RequestBody CreateBatteryRequest req) {
        return ApiResponse.ok(BatteryResponse.from(batteryService.create(req)));
    }

    @GetMapping("/{id}")
    public ApiResponse<BatteryResponse> getById(@PathVariable Long id) {
        return ApiResponse.ok(BatteryResponse.from(batteryService.getById(id)));
    }

    @GetMapping
    public ApiResponse<Page<BatteryResponse>> search(
            @RequestParam(required = false) Long batchId,
            @RequestParam(required = false) BatteryStatus status,
            @RequestParam(required = false) String keyword,
            Pageable pageable) {
        return ApiResponse.ok(batteryService.search(batchId, status, keyword, pageable).map(BatteryResponse::from));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('OPERATOR','SUPERVISOR','ADMIN')")
    public ApiResponse<BatteryResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam BatteryStatus status) {
        return ApiResponse.ok(BatteryResponse.from(batteryService.updateStatus(id, status)));
    }
}
