package com.battery.passport.repository;

import com.battery.passport.domain.audit.AiReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiReportRepository extends JpaRepository<AiReport, Long> {
    List<AiReport> findByBatteryIdOrderByCreatedAtDesc(Long batteryId);
}
