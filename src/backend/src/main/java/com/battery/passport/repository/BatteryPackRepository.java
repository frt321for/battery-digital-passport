package com.battery.passport.repository;

import com.battery.passport.domain.battery.BatteryPack;
import com.battery.passport.domain.battery.BatteryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BatteryPackRepository extends JpaRepository<BatteryPack, Long> {

    Optional<BatteryPack> findByCode(String code);

    Page<BatteryPack> findByBatchId(Long batchId, Pageable pageable);

    Page<BatteryPack> findByStatus(BatteryStatus status, Pageable pageable);

    @Query("SELECT b FROM BatteryPack b WHERE " +
           "(:batchId IS NULL OR b.batch.id = :batchId) AND " +
           "(:status IS NULL OR b.status = :status) AND " +
           "(:keyword IS NULL OR b.code LIKE %:keyword% OR b.source LIKE %:keyword%)")
    Page<BatteryPack> search(@Param("batchId") Long batchId,
                             @Param("status") BatteryStatus status,
                             @Param("keyword") String keyword,
                             Pageable pageable);

    long countByStatus(BatteryStatus status);

    long countByBatchId(Long batchId);

    Optional<BatteryPack> findByQrCode(String qrCode);
}
