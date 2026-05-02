package com.battery.passport.api;

import com.battery.passport.api.dto.BatchResponse;
import com.battery.passport.common.ApiResponse;
import com.battery.passport.service.BatchService;
import com.battery.passport.service.dto.CreateBatchRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/batches")
public class BatchController {

    private final BatchService batchService;

    public BatchController(BatchService batchService) {
        this.batchService = batchService;
    }

    @PostMapping
    public ApiResponse<BatchResponse> create(@Valid @RequestBody CreateBatchRequest req) {
        return ApiResponse.ok(BatchResponse.from(batchService.create(req)));
    }

    @GetMapping("/{id}")
    public ApiResponse<BatchResponse> getById(@PathVariable Long id) {
        return ApiResponse.ok(BatchResponse.from(batchService.getById(id)));
    }

    @GetMapping
    public ApiResponse<Page<BatchResponse>> list(Pageable pageable) {
        return ApiResponse.ok(batchService.list(pageable).map(BatchResponse::from));
    }

    @PostMapping("/{id}/freeze")
    public ApiResponse<Void> freeze(@PathVariable Long id, @RequestParam String reason) {
        batchService.freeze(id, reason);
        return ApiResponse.ok(null);
    }

    @PostMapping("/{id}/unfreeze")
    public ApiResponse<Void> unfreeze(@PathVariable Long id) {
        batchService.unfreeze(id);
        return ApiResponse.ok(null);
    }
}
