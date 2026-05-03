package com.battery.passport.api;

import com.battery.passport.api.dto.PassportResponse;
import com.battery.passport.common.ApiResponse;
import com.battery.passport.service.PassportService;
import com.battery.passport.service.dto.UpdatePassportRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/passports")
public class PassportController {

    private final PassportService passportService;

    public PassportController(PassportService passportService) {
        this.passportService = passportService;
    }

    @GetMapping("/by-battery/{batteryId}")
    public ApiResponse<PassportResponse> getByBatteryId(@PathVariable Long batteryId) {
        return ApiResponse.ok(PassportResponse.from(passportService.getByBatteryId(batteryId)));
    }

    @GetMapping("/by-no/{passportNo}")
    public ApiResponse<PassportResponse> getByPassportNo(@PathVariable String passportNo) {
        return ApiResponse.ok(PassportResponse.from(passportService.getByPassportNo(passportNo)));
    }

    @PutMapping("/{batteryId}/external-ref")
    @PreAuthorize("hasAnyRole('OPERATOR','SUPERVISOR','ADMIN')")
    public ApiResponse<PassportResponse> updateExternalRef(
            @PathVariable Long batteryId,
            @Valid @RequestBody UpdatePassportRequest req) {
        return ApiResponse.ok(PassportResponse.from(passportService.updateExternalRef(batteryId, req)));
    }

    @PostMapping("/{batteryId}/activate")
    @PreAuthorize("hasAnyRole('OPERATOR','SUPERVISOR','ADMIN')")
    public ApiResponse<PassportResponse> activate(@PathVariable Long batteryId) {
        return ApiResponse.ok(PassportResponse.from(passportService.activate(batteryId)));
    }
}
