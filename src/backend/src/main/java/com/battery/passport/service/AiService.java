package com.battery.passport.service;

import com.battery.passport.domain.battery.BatteryPack;
import com.battery.passport.domain.scoring.ScoringRecord;
import com.battery.passport.domain.workorder.WorkOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * AI 辅助服务 — 生成解释、建议和报告草稿
 * 首版使用模板生成，后续可接入 LLM API
 */
@Service
public class AiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);

    /**
     * 生成评分解释
     */
    public String explainScoring(ScoringRecord record, BatteryPack battery) {
        if (record == null) return "暂无评分记录";

        StringBuilder sb = new StringBuilder();
        sb.append("电池包 ").append(battery.getCode()).append(" 评分结果：\n");
        sb.append("- 结论：").append(record.getConclusion()).append("\n");
        sb.append("- 风险等级：").append(record.getRiskLevel()).append("\n");
        sb.append("- 命中规则数：").append(countHitRules(record.getHitRules())).append("\n");

        if (record.isOverridden()) {
            sb.append("- 人工覆盖：是（").append(record.getOverriddenBy()).append("）\n");
            sb.append("- 覆盖原因：").append(record.getOverrideReason()).append("\n");
        }

        sb.append("\n建议：");
        sb.append(switch (record.getConclusion()) {
            case RESALE -> "电池状态良好，可直接转售。建议出库前做最终外观检查。";
            case REPAIR -> "电池存在中等风险，建议安排返修后复测。重点关注温度和电压异常。";
            case CASCADE -> "电池不适合原场景使用，但可梯次利用于储能等低要求场景。";
            case SCRAP -> "电池存在严重风险，建议报废处理。务必记录报废原因和证据。";
            case MANUAL_REVIEW -> "自动评分无法确定结论，需要质检员人工复核。";
        });

        return sb.toString();
    }

    /**
     * 生成返修建议
     */
    public String suggestRepair(BatteryPack battery, ScoringRecord record) {
        StringBuilder sb = new StringBuilder();
        sb.append("返修建议 — ").append(battery.getCode()).append("：\n");

        if (record != null && record.getRiskLevel() != null) {
            sb.append(switch (record.getRiskLevel()) {
                case HIGH, CRITICAL -> "1. 优先检查电芯连接和 BMS 通信\n2. 测量各电芯电压一致性\n3. 检查温控系统\n4. 如有鼓包或漏液，直接报废";
                case MEDIUM -> "1. 检查连接器是否松动\n2. 测试充放电循环性能\n3. 校准 BMS 参数";
                case LOW -> "1. 常规保养和清洁\n2. 更新固件\n3. 复测确认";
            });
        } else {
            sb.append("暂无足够数据生成建议，请先完成检测和评分。");
        }

        return sb.toString();
    }

    /**
     * 生成出库报告草稿
     */
    public String generateExportReport(BatteryPack battery, ScoringRecord record,
                                        List<WorkOrder> workOrders, String passportNo) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 电池出库报告 ===\n\n");
        sb.append("电池编号：").append(battery.getCode()).append("\n");
        sb.append("型号：").append(battery.getModel()).append("\n");
        sb.append("护照编号：").append(passportNo).append("\n\n");

        sb.append("【评分结果】\n");
        if (record != null) {
            sb.append("结论：").append(record.getConclusion()).append("\n");
            sb.append("风险等级：").append(record.getRiskLevel()).append("\n");
            if (record.isOverridden()) {
                sb.append("人工覆盖：").append(record.getOverriddenBy())
                  .append("（原因：").append(record.getOverrideReason()).append("）\n");
            }
        } else {
            sb.append("暂无评分记录\n");
        }

        if (workOrders != null && !workOrders.isEmpty()) {
            sb.append("\n【工单记录】\n");
            for (WorkOrder wo : workOrders) {
                sb.append("- ").append(wo.getType()).append(": ")
                  .append(wo.getStatus()).append(" - ")
                  .append(wo.getResult() != null ? wo.getResult() : "无结果").append("\n");
            }
        }

        sb.append("\n【风险说明】\n");
        sb.append("本报告基于系统自动评估和人工记录生成，出库前请确认所有工单已完成。\n");

        return sb.toString();
    }

    private int countHitRules(String hitRules) {
        if (hitRules == null || hitRules.isEmpty()) return 0;
        return hitRules.split(",").length;
    }
}
