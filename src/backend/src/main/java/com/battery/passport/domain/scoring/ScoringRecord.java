package com.battery.passport.domain.scoring;

import com.battery.passport.common.BaseEntity;
import com.battery.passport.domain.battery.BatteryPack;
import jakarta.persistence.*;

@Entity
@Table(name = "scoring_record")
public class ScoringRecord extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "battery_id", nullable = false)
    private BatteryPack battery;

    @Column(name = "rule_version", nullable = false)
    private int ruleVersion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ScoringConclusion conclusion;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 32)
    private RiskLevel riskLevel;

    /** 命中规则 ID 列表，逗号分隔 */
    @Column(name = "hit_rules", length = 512)
    private String hitRules;

    /** 输入数据摘要 JSON */
    @Column(name = "input_summary", columnDefinition = "TEXT")
    private String inputSummary;

    @Column(nullable = false)
    private boolean overridden = false;

    @Column(name = "override_reason", length = 512)
    private String overrideReason;

    @Column(name = "overridden_by", length = 64)
    private String overriddenBy;

    public BatteryPack getBattery() { return battery; }
    public void setBattery(BatteryPack battery) { this.battery = battery; }
    public int getRuleVersion() { return ruleVersion; }
    public void setRuleVersion(int ruleVersion) { this.ruleVersion = ruleVersion; }
    public ScoringConclusion getConclusion() { return conclusion; }
    public void setConclusion(ScoringConclusion conclusion) { this.conclusion = conclusion; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }
    public String getHitRules() { return hitRules; }
    public void setHitRules(String hitRules) { this.hitRules = hitRules; }
    public String getInputSummary() { return inputSummary; }
    public void setInputSummary(String inputSummary) { this.inputSummary = inputSummary; }
    public boolean isOverridden() { return overridden; }
    public void setOverridden(boolean overridden) { this.overridden = overridden; }
    public String getOverrideReason() { return overrideReason; }
    public void setOverrideReason(String overrideReason) { this.overrideReason = overrideReason; }
    public String getOverriddenBy() { return overriddenBy; }
    public void setOverriddenBy(String overriddenBy) { this.overriddenBy = overriddenBy; }
}
