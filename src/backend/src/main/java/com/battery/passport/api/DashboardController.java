package com.battery.passport.api;

import com.battery.passport.common.ApiResponse;
import com.battery.passport.domain.battery.BatteryStatus;
import com.battery.passport.domain.workorder.WorkOrderStatus;
import com.battery.passport.repository.BatchRepository;
import com.battery.passport.service.BatteryService;
import com.battery.passport.service.WorkOrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final BatteryService batteryService;
    private final WorkOrderService workOrderService;
    private final BatchRepository batchRepository;

    public DashboardController(BatteryService batteryService, WorkOrderService workOrderService, BatchRepository batchRepository) {
        this.batteryService = batteryService;
        this.workOrderService = workOrderService;
        this.batchRepository = batchRepository;
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats() {
        long totalBatteries = batteryService.countByStatus(BatteryStatus.ADMITTED)
                + batteryService.countByStatus(BatteryStatus.PENDING_INSPECTION)
                + batteryService.countByStatus(BatteryStatus.PENDING_SCORING)
                + batteryService.countByStatus(BatteryStatus.PENDING_REPAIR)
                + batteryService.countByStatus(BatteryStatus.PENDING_SHIPMENT)
                + batteryService.countByStatus(BatteryStatus.FROZEN);

        long riskCount = batteryService.countByStatus(BatteryStatus.FROZEN)
                + batteryService.countByStatus(BatteryStatus.PENDING_REPAIR);

        long pendingOrders = workOrderService.countByStatus(WorkOrderStatus.PENDING)
                + workOrderService.countByStatus(WorkOrderStatus.IN_PROGRESS);

        return ApiResponse.ok(Map.of(
                "totalBatteries", totalBatteries,
                "riskCount", riskCount,
                "frozenBatches", batchRepository.countByFrozen(true),
                "pendingOrders", pendingOrders
        ));
    }

    @GetMapping("/status-counts")
    public ApiResponse<Map<String, Long>> statusCounts() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (BatteryStatus status : BatteryStatus.values()) {
            long count = batteryService.countByStatus(status);
            if (count > 0) {
                counts.put(status.name(), count);
            }
        }
        return ApiResponse.ok(counts);
    }
}
