package com.battery.passport.domain.audit;

import com.battery.passport.common.BaseEntity;
import com.battery.passport.domain.battery.BatteryPack;
import jakarta.persistence.*;

@Entity
@Table(name = "lifecycle_event", indexes = {
    @Index(name = "idx_event_battery", columnList = "battery_id"),
    @Index(name = "idx_event_type", columnList = "event_type"),
    @Index(name = "idx_event_created", columnList = "created_at")
})
public class LifecycleEvent extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "battery_id", nullable = false)
    private BatteryPack battery;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 64)
    private EventType eventType;

    @Column(columnDefinition = "TEXT")
    private String payload;

    @Column(length = 64)
    private String operator;

    public BatteryPack getBattery() { return battery; }
    public void setBattery(BatteryPack battery) { this.battery = battery; }

    public EventType getEventType() { return eventType; }
    public void setEventType(EventType eventType) { this.eventType = eventType; }

    public String getPayload() { return payload; }
    public void setPayload(String payload) { this.payload = payload; }

    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }
}
