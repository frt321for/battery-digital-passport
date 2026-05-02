package com.battery.passport.service;

import com.battery.passport.domain.telemetry.TelemetryEvent;
import com.battery.passport.repository.TelemetryEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TelemetryService {

    private final TelemetryEventRepository repository;
    private final Optional<DeviceShadowService> shadowService;

    public TelemetryService(TelemetryEventRepository repository,
                            @Autowired(required = false) Optional<DeviceShadowService> shadowService) {
        this.repository = repository;
        this.shadowService = shadowService;
    }

    public TelemetryEvent ingest(TelemetryEvent event) {
        TelemetryEvent saved = repository.save(event);
        shadowService.ifPresent(s -> s.updateFromTelemetry(saved));
        return saved;
    }

    @Transactional(readOnly = true)
    public List<TelemetryEvent> getRecent(Long batteryId) {
        return repository.findTop50ByBatteryIdOrderByRecordedAtDesc(batteryId);
    }

    @Transactional(readOnly = true)
    public Page<TelemetryEvent> getByTimeRange(Long batteryId, Instant from, Instant to, Pageable pageable) {
        return repository.findByBatteryIdAndTimeRange(batteryId, from, to, pageable);
    }

    @Transactional(readOnly = true)
    public Page<TelemetryEvent> getByBatteryId(Long batteryId, Pageable pageable) {
        return repository.findByBatteryId(batteryId, pageable);
    }
}
