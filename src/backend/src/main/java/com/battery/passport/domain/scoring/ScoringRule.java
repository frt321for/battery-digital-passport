package com.battery.passport.domain.scoring;

import com.battery.passport.common.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "scoring_rule")
public class ScoringRule extends BaseEntity {

    @Column(nullable = false)
    private int version = 1;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    /** JSON 条件表达式，如 {"field":"temperature","op":">","value":50} */
    @Column(name = "condition_expr", nullable = false, columnDefinition = "TEXT")
    private String conditionExpr;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 32)
    private RiskLevel riskLevel = RiskLevel.MEDIUM;

    @Column(name = "conclusion", length = 64)
    private String conclusion;

    @Column(nullable = false)
    private boolean enabled = true;

    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getConditionExpr() { return conditionExpr; }
    public void setConditionExpr(String conditionExpr) { this.conditionExpr = conditionExpr; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }
    public String getConclusion() { return conclusion; }
    public void setConclusion(String conclusion) { this.conclusion = conclusion; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
