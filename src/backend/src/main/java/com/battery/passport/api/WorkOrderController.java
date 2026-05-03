package com.battery.passport.api;

import com.battery.passport.common.ApiResponse;
import com.battery.passport.domain.workorder.WorkOrder;
import com.battery.passport.domain.workorder.WorkOrderStatus;
import com.battery.passport.domain.workorder.WorkOrderType;
import com.battery.passport.service.WorkOrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/workorders")
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    public WorkOrderController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPERVISOR','ADMIN')")
    public ApiResponse<WorkOrder> create(@RequestBody Map<String, Object> body) {
        WorkOrderType type = WorkOrderType.valueOf((String) body.get("type"));
        Long batteryId = body.containsKey("batteryId") ? Long.valueOf(body.get("batteryId").toString()) : null;
        Long batchId = body.containsKey("batchId") ? Long.valueOf(body.get("batchId").toString()) : null;
        String description = (String) body.getOrDefault("description", "");
        String assignee = (String) body.get("assignee");
        return ApiResponse.ok(workOrderService.create(type, batteryId, batchId, description, assignee));
    }

    @GetMapping("/{id}")
    public ApiResponse<WorkOrder> getById(@PathVariable Long id) {
        return ApiResponse.ok(workOrderService.getById(id));
    }

    @GetMapping
    public ApiResponse<Page<WorkOrder>> list(
            @RequestParam(required = false) WorkOrderStatus status,
            Pageable pageable) {
        return ApiResponse.ok(workOrderService.list(status, pageable));
    }

    @GetMapping("/battery/{batteryId}")
    public ApiResponse<Page<WorkOrder>> getByBatteryId(@PathVariable Long batteryId, Pageable pageable) {
        return ApiResponse.ok(workOrderService.getByBatteryId(batteryId, pageable));
    }

    @PostMapping("/{id}/transition")
    @PreAuthorize("hasAnyRole('TECHNICIAN','INSPECTOR','SUPERVISOR','ADMIN')")
    public ApiResponse<WorkOrder> transition(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        WorkOrderStatus newStatus = WorkOrderStatus.valueOf(body.get("status"));
        String result = body.get("result");
        String operator = body.getOrDefault("operator", "system");
        return ApiResponse.ok(workOrderService.transition(id, newStatus, result, operator));
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Long>> stats() {
        return ApiResponse.ok(Map.of(
                "pending", workOrderService.countByStatus(WorkOrderStatus.PENDING),
                "inProgress", workOrderService.countByStatus(WorkOrderStatus.IN_PROGRESS),
                "review", workOrderService.countByStatus(WorkOrderStatus.REVIEW),
                "completed", workOrderService.countByStatus(WorkOrderStatus.COMPLETED)
        ));
    }
}
