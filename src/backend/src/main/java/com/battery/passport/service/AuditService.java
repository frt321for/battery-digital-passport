package com.battery.passport.service;

import com.battery.passport.domain.audit.EventType;
import com.battery.passport.domain.audit.LifecycleEvent;
import com.battery.passport.domain.battery.BatteryPack;
import com.battery.passport.repository.LifecycleEventRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AuditService {

    private final LifecycleEventRepository eventRepository;

    public AuditService(LifecycleEventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public LifecycleEvent record(BatteryPack battery, EventType type, String payload, String operator) {
        LifecycleEvent event = new LifecycleEvent();
        event.setBattery(battery);
        event.setEventType(type);
        event.setPayload(payload);
        event.setOperator(operator);
        return eventRepository.save(event);
    }

    @Transactional(readOnly = true)
    public List<LifecycleEvent> getByBatteryId(Long batteryId) {
        return eventRepository.findByBatteryIdOrderByCreatedAtDesc(batteryId);
    }

    @Transactional(readOnly = true)
    public Page<LifecycleEvent> getByBatteryId(Long batteryId, Pageable pageable) {
        return eventRepository.findByBatteryId(batteryId, pageable);
    }
}
