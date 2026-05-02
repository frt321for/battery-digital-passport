package com.battery.passport.repository;

import com.battery.passport.domain.audit.EventType;
import com.battery.passport.domain.audit.LifecycleEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LifecycleEventRepository extends JpaRepository<LifecycleEvent, Long> {

    List<LifecycleEvent> findByBatteryIdOrderByCreatedAtDesc(Long batteryId);

    Page<LifecycleEvent> findByBatteryId(Long batteryId, Pageable pageable);

    Page<LifecycleEvent> findByEventType(EventType eventType, Pageable pageable);
}
