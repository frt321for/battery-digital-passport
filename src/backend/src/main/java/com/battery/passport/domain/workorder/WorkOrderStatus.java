package com.battery.passport.domain.workorder;

public enum WorkOrderStatus {
    PENDING,     // 待分派
    IN_PROGRESS, // 处理中
    REVIEW,      // 待复核
    COMPLETED,   // 已完成
    REJECTED,    // 已驳回
    CANCELLED    // 已取消
}
