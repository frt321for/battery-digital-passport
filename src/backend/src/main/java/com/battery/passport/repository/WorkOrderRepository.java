package com.battery.passport.repository;

import com.battery.passport.domain.workorder.WorkOrder;
import com.battery.passport.domain.workorder.WorkOrderStatus;
import com.battery.passport.domain.workorder.WorkOrderType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {

    Page<WorkOrder> findByStatus(WorkOrderStatus status, Pageable pageable);

    Page<WorkOrder> findByBatteryId(Long batteryId, Pageable pageable);

    List<WorkOrder> findByBatteryId(Long batteryId);

    Page<WorkOrder> findByType(WorkOrderType type, Pageable pageable);

    long countByStatus(WorkOrderStatus status);
}
