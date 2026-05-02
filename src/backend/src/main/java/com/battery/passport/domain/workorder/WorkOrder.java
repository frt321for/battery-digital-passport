package com.battery.passport.domain.workorder;

import com.battery.passport.common.BaseEntity;
import com.battery.passport.domain.battery.BatteryPack;
import com.battery.passport.domain.batch.Batch;
import jakarta.persistence.*;

@Entity
@Table(name = "work_order")
public class WorkOrder extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private WorkOrderType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private WorkOrderStatus status = WorkOrderStatus.PENDING;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "battery_id")
    private BatteryPack battery;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "batch_id")
    private Batch batch;

    @Column(length = 64)
    private String assignee;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String result;

    /** 附件路径，逗号分隔 */
    @Column(length = 1024)
    private String attachments;

    @Column(name = "next_status", length = 32)
    private String nextStatus;

    public WorkOrderType getType() { return type; }
    public void setType(WorkOrderType type) { this.type = type; }
    public WorkOrderStatus getStatus() { return status; }
    public void setStatus(WorkOrderStatus status) { this.status = status; }
    public BatteryPack getBattery() { return battery; }
    public void setBattery(BatteryPack battery) { this.battery = battery; }
    public Batch getBatch() { return batch; }
    public void setBatch(Batch batch) { this.batch = batch; }
    public String getAssignee() { return assignee; }
    public void setAssignee(String assignee) { this.assignee = assignee; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public String getAttachments() { return attachments; }
    public void setAttachments(String attachments) { this.attachments = attachments; }
    public String getNextStatus() { return nextStatus; }
    public void setNextStatus(String nextStatus) { this.nextStatus = nextStatus; }
}
