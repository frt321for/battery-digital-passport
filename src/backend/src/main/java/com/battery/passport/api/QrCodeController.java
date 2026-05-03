package com.battery.passport.api;

import com.battery.passport.common.ApiResponse;
import com.battery.passport.domain.battery.BatteryPack;
import com.battery.passport.repository.BatteryPackRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/batteries")
public class QrCodeController {

    private final BatteryPackRepository batteryRepository;

    public QrCodeController(BatteryPackRepository batteryRepository) {
        this.batteryRepository = batteryRepository;
    }

    @PostMapping("/{id}/bind-qr")
    @PreAuthorize("hasAnyRole('OPERATOR','INSPECTOR','ADMIN')")
    public ApiResponse<Map<String, String>> bindQrCode(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String qrCode = body.get("qrCode");
        if (qrCode == null || qrCode.isBlank()) {
            throw new IllegalArgumentException("QR码不能为空");
        }

        BatteryPack battery = batteryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("电池包不存在: " + id));

        battery.setQrCode(qrCode);
        batteryRepository.save(battery);

        return ApiResponse.ok(Map.of("qrCode", qrCode, "batteryCode", battery.getCode()));
    }

    @GetMapping("/by-qr/{qrCode}")
    public ApiResponse<BatteryPack> getByQrCode(@PathVariable String qrCode) {
        return ApiResponse.ok(batteryRepository.findByQrCode(qrCode)
                .orElseThrow(() -> new EntityNotFoundException("未找到QR码对应的电池包: " + qrCode)));
    }
}
