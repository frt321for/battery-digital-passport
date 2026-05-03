package com.battery.passport.domain.auth;

/**
 * 用户角色 — 对应项目文档中的 7 种角色
 * 权限矩阵见项目文档"权限与审计"章节
 */
public enum Role {
    /** 仓库操作员：登记资产、绑定二维码、入库出库 */
    OPERATOR,
    /** 质检员：录入检测、上传附件、发起复测 */
    INSPECTOR,
    /** 维修人员：处理返修工单 */
    TECHNICIAN,
    /** 运营主管：冻结资产、审批覆盖、审批出库 */
    SUPERVISOR,
    /** 销售/交付人员：导出护照和风险说明 */
    SALES,
    /** 审计人员：只读，可导出审计包 */
    AUDITOR,
    /** 系统管理员：全部权限 */
    ADMIN
}
