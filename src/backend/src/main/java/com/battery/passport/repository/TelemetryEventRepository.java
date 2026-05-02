package com.battery.passport.repository;

import com.battery.passport.domain.telemetry.TelemetryEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface TelemetryEventRepository extends JpaRepository<TelemetryEvent, Long> {

    List<TelemetryEvent> findTop50ByBatteryIdOrderByRecordedAtDesc(Long batteryId);

    List<TelemetryEvent> findTop5ByBatteryIdOrderByRecordedAtDesc(Long batteryId);

    @Query("SELECT t FROM TelemetryEvent t WHERE t.batteryId = :batteryId AND t.recordedAt BETWEEN :from AND :to ORDER BY t.recordedAt DESC")
    Page<TelemetryEvent> findByBatteryIdAndTimeRange(
            @Param("batteryId") Long batteryId,
            @Param("from") Instant from,
            @Param("to") Instant to,
            Pageable pageable);

    @Query("SELECT t FROM TelemetryEvent t WHERE t.batteryId = :batteryId ORDER BY t.recordedAt DESC")
    Page<TelemetryEvent> findByBatteryId(@Param("batteryId") Long batteryId, Pageable pageable);
}
