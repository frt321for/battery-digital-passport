package com.battery.passport.domain.battery;

public enum BatteryStatus {
    PENDING_ADMISSION,      // 待入库
    ADMITTED,               // 已入库
    PENDING_INSPECTION,     // 待检测
    INSPECTED,              // 已检测
    PENDING_SCORING,        // 待评分
    PENDING_REVIEW,         // 待复核
    PENDING_REPAIR,         // 待返修
    PENDING_SEAL,           // 待封存
    PENDING_SCRAP,          // 待报废
    PENDING_SHIPMENT,       // 待出库
    IN_PROCESS,             // 处理中
    SHIPPED,                // 已出库
    SCRAPPED,               // 已报废
    SEALED,                 // 已封存
    FROZEN                  // 已冻结
}
