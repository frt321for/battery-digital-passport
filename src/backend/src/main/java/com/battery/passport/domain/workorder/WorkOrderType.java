package com.battery.passport.domain.workorder;

public enum WorkOrderType {
    REPAIR,       // 返修
    RETEST,       // 复测
    SEAL,         // 封存
    SCRAP,        // 报废
    EXPORT_CHECK, // 出库检查
    INVESTIGATION // 异常调查
}
