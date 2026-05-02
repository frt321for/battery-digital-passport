package com.battery.passport.domain.battery;

import com.battery.passport.common.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "inspection_record")
public class InspectionRecord extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "battery_id", nullable = false)
    private BatteryPack battery;

    @Column(name = "inspector", length = 64)
    private String inspector;

    @Column(name = "inspection_type", length = 64)
    private String inspectionType;

    @Column(columnDefinition = "TEXT")
    private String items;

    @Column(columnDefinition = "TEXT")
    private String conclusion;

    @Column(name = "attachments", length = 1024)
    private String attachments;

    @Column(name = "needs_retest")
    private boolean needsRetest;

    public BatteryPack getBattery() { return battery; }
    public void setBattery(BatteryPack battery) { this.battery = battery; }
    public String getInspector() { return inspector; }
    public void setInspector(String inspector) { this.inspector = inspector; }
    public String getInspectionType() { return inspectionType; }
    public void setInspectionType(String inspectionType) { this.inspectionType = inspectionType; }
    public String getItems() { return items; }
    public void setItems(String items) { this.items = items; }
    public String getConclusion() { return conclusion; }
    public void setConclusion(String conclusion) { this.conclusion = conclusion; }
    public String getAttachments() { return attachments; }
    public void setAttachments(String attachments) { this.attachments = attachments; }
    public boolean isNeedsRetest() { return needsRetest; }
    public void setNeedsRetest(boolean needsRetest) { this.needsRetest = needsRetest; }
}
