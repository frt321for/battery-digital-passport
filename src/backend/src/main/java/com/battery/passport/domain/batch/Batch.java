package com.battery.passport.domain.batch;

import com.battery.passport.common.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "batch")
public class Batch extends BaseEntity {

    @Column(nullable = false, unique = true, length = 64)
    private String name;

    @Column(length = 128)
    private String source;

    @Column(name = "risk_tag", length = 32)
    private String riskTag;

    @Column(nullable = false)
    private boolean frozen = false;

    @Column(name = "frozen_reason", length = 512)
    private String frozenReason;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getRiskTag() { return riskTag; }
    public void setRiskTag(String riskTag) { this.riskTag = riskTag; }

    public boolean isFrozen() { return frozen; }
    public void setFrozen(boolean frozen) { this.frozen = frozen; }

    public String getFrozenReason() { return frozenReason; }
    public void setFrozenReason(String frozenReason) { this.frozenReason = frozenReason; }
}
