package com.battery.passport.repository;

import com.battery.passport.domain.scoring.ScoringRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScoringRecordRepository extends JpaRepository<ScoringRecord, Long> {

    List<ScoringRecord> findByBatteryIdOrderByCreatedAtDesc(Long batteryId);

    ScoringRecord findFirstByBatteryIdOrderByCreatedAtDesc(Long batteryId);
}
