package com.battery.passport.repository;

import com.battery.passport.domain.battery.InspectionRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InspectionRecordRepository extends JpaRepository<InspectionRecord, Long> {
    List<InspectionRecord> findByBatteryIdOrderByCreatedAtDesc(Long batteryId);
}
