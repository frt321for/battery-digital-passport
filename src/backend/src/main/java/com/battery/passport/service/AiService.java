package com.battery.passport.service;

import com.battery.passport.domain.battery.BatteryPack;
import com.battery.passport.domain.scoring.ScoringRecord;
import com.battery.passport.domain.workorder.WorkOrder;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class AiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);

    private static final String SYSTEM_PROMPT = """
            你是「退役电池数字护照与翻新流转平台」的 AI 分析助手。

            ## 平台背景
            本平台管理电动车电池包、储能电池模组和工业 UPS 电池退役后的全生命周期：
            入库登记 → 数字护照初始化 → BMS 遥测采集 → 自动评分 → 人工复核 → 返修/复测/封存/报废/出库 → 审计导出。

            ## 核心业务对象
            - 电池包（BatteryPack）：平台核心资产，承载身份、状态、批次和生命周期事件。
            - 批次（Batch）：同来源的一组电池包，用于风险聚合和批量操作。
            - 数字护照（DigitalPassport）：电池包对外可读的身份、检测、流转和风险档案。
            - 遥测事件（TelemetryEvent）：模拟 BMS 上报的电压、温度、循环次数、告警码。
            - 评分记录（ScoringRecord）：规则版本、输入数据、结论（转售/翻修/梯次利用/报废/人工复核）和人工覆盖历史。
            - 工单（WorkOrder）：返修、复测、封存、报废、出库检查等操作载体。

            ## 评分体系
            - 风险等级：LOW → MEDIUM → HIGH → CRITICAL
            - 结论映射：LOW=可转售，MEDIUM=需翻修，HIGH=梯次利用，CRITICAL=报废
            - 评分必须保留输入数据、规则版本、命中规则，人工覆盖必须记录原因和责任人。

            ## 工单状态机
            待分派 → 处理中 → 待复核 → 已完成/已驳回/已取消

            ## 你的职责
            1. 评分解释：用通俗语言解释评分结论、命中规则和风险含义
            2. 返修建议：根据风险等级给出具体的检查步骤和维修建议
            3. 出库报告：汇总电池全生命周期数据，生成结构化的出库报告
            4. 批次风险分析：分析同批次电池的异常模式和风险传播

            ## 输出要求
            - 使用中文，专业但通俗易懂
            - 结构化输出，使用标题和列表
            - 给出明确的行动建议，不要模棱两该
            - 涉及安全风险时必须明确警告
            """;

    @Value("${ai.base-url}")
    private String baseUrl;

    @Value("${ai.api-key}")
    private String apiKey;

    @Value("${ai.model}")
    private String model;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public String explainScoring(ScoringRecord record, BatteryPack battery) {
        if (record == null) return "暂无评分记录，请先对电池包执行评分。";

        String prompt = String.format(
                "请解释以下电池包的评分结果：\n\n" +
                "【电池信息】\n" +
                "- 编号：%s\n" +
                "- 型号：%s\n" +
                "- 来源：%s\n" +
                "- 当前状态：%s\n\n" +
                "【评分结果】\n" +
                "- 结论：%s\n" +
                "- 风险等级：%s\n" +
                "- 命中规则：%s\n" +
                "- 人工覆盖：%s\n" +
                "%s\n\n" +
                "请解释：1) 这个结论意味着什么 2) 命中规则的风险含义 3) 下一步建议",
                battery.getCode(), battery.getModel(),
                battery.getSource() != null ? battery.getSource() : "未知",
                battery.getStatus(),
                record.getConclusion(), record.getRiskLevel(),
                record.getHitRules() != null && !record.getHitRules().isEmpty() ? record.getHitRules() : "无命中",
                record.isOverridden() ? "是（操作人：" + record.getOverriddenBy() + "）" : "否",
                record.isOverridden() ? "- 覆盖原因：" + record.getOverrideReason() : ""
        );

        return callLlm(prompt);
    }

    public String suggestRepair(BatteryPack battery, ScoringRecord record) {
        String prompt = String.format(
                "请为以下电池包给出返修建议：\n\n" +
                "【电池信息】\n" +
                "- 编号：%s\n" +
                "- 型号：%s\n" +
                "- 额定容量：%s Ah\n" +
                "- 外观状态：%s\n\n" +
                "【评分信息】\n" +
                "- 结论：%s\n" +
                "- 风险等级：%s\n" +
                "- 命中规则：%s\n\n" +
                "请给出：1) 返修前检查清单 2) 具体维修步骤 3) 复测要求 4) 安全注意事项",
                battery.getCode(), battery.getModel(),
                battery.getRatedCapacityAh() != null ? battery.getRatedCapacityAh() : "未知",
                battery.getAppearance() != null ? battery.getAppearance() : "未知",
                record != null ? record.getConclusion() : "未评分",
                record != null ? record.getRiskLevel() : "未知",
                record != null && record.getHitRules() != null ? record.getHitRules() : "无"
        );

        return callLlm(prompt);
    }

    public String generateExportReport(BatteryPack battery, ScoringRecord record,
                                        List<WorkOrder> workOrders, String passportNo) {
        StringBuilder workOrderSection = new StringBuilder();
        if (workOrders != null && !workOrders.isEmpty()) {
            for (WorkOrder wo : workOrders) {
                workOrderSection.append(String.format("  - 类型：%s | 状态：%s | 负责人：%s | 结果：%s\n",
                        wo.getType(), wo.getStatus(),
                        wo.getAssignee() != null ? wo.getAssignee() : "未分配",
                        wo.getResult() != null ? wo.getResult() : "进行中"));
            }
        } else {
            workOrderSection.append("  无工单记录\n");
        }

        String prompt = String.format(
                "请生成一份正式的电池出库报告：\n\n" +
                "【基本信息】\n" +
                "- 电池编号：%s\n" +
                "- 型号：%s\n" +
                "- 来源：%s\n" +
                "- 护照编号：%s\n" +
                "- 额定容量：%s Ah\n\n" +
                "【评分结果】\n" +
                "- 结论：%s\n" +
                "- 风险等级：%s\n" +
                "- 人工覆盖：%s\n\n" +
                "【工单记录】\n%s\n" +
                "请生成包含以下章节的报告：\n" +
                "1. 基本信息摘要\n" +
                "2. 质检与评分结果\n" +
                "3. 维修与复测记录\n" +
                "4. 风险评估与说明\n" +
                "5. 出库建议与免责条款",
                battery.getCode(), battery.getModel(),
                battery.getSource() != null ? battery.getSource() : "未知",
                passportNo != null ? passportNo : "未生成",
                battery.getRatedCapacityAh() != null ? battery.getRatedCapacityAh() : "未知",
                record != null ? record.getConclusion() : "未评分",
                record != null ? record.getRiskLevel() : "未知",
                record != null && record.isOverridden() ? "是（" + record.getOverriddenBy() + "）" : "否",
                workOrderSection
        );

        return callLlm(prompt);
    }

    public String analyzeBatchRisk(String batchName, int totalBatteries, int riskCount, List<String> riskReasons) {
        StringBuilder reasons = new StringBuilder();
        if (riskReasons != null && !riskReasons.isEmpty()) {
            for (String reason : riskReasons) {
                reasons.append("  - ").append(reason).append("\n");
            }
        } else {
            reasons.append("  暂无详细异常记录\n");
        }

        String prompt = String.format(
                "请分析以下批次的风险情况：\n\n" +
                "【批次信息】\n" +
                "- 批次编号：%s\n" +
                "- 电池总数：%d\n" +
                "- 风险电池数：%d\n" +
                "- 风险比例：%.1f%%\n\n" +
                "【异常详情】\n%s\n" +
                "请给出：1) 风险评估 2) 是否建议冻结批次 3) 处置建议 4) 后续监控要点",
                batchName, totalBatteries, riskCount,
                totalBatteries > 0 ? (riskCount * 100.0 / totalBatteries) : 0.0,
                reasons
        );

        return callLlm(prompt);
    }

    private String callLlm(String userPrompt) {
        try {
            Map<String, Object> body = Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of("role", "system", "content", SYSTEM_PROMPT),
                            Map.of("role", "user", "content", userPrompt)
                    ),
                    "max_tokens", 1000,
                    "temperature", 0.3
            );

            String responseBody = RestClient.builder()
                    .baseUrl(baseUrl)
                    .build()
                    .post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .body(body)
                    .retrieve()
                    .body(String.class);

            JsonNode json = objectMapper.readTree(responseBody);
            String content = json.path("choices").path(0).path("message").path("content").asText();

            if (content == null || content.isEmpty()) {
                log.warn("LLM returned empty response: {}", responseBody);
                return "AI 服务返回了空响应，请稍后重试。";
            }

            log.info("LLM response received, model={}, length={}", model, content.length());
            return content;

        } catch (Exception e) {
            log.error("LLM call failed: {}", e.getMessage(), e);
            return "AI 服务调用失败：" + e.getMessage() + "\n请检查 AI 配置或稍后重试。";
        }
    }
}
