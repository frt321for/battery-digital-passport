package com.battery.passport.domain.telemetry;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "telemetry_event", indexes = {
    @Index(name = "idx_telemetry_battery", columnList = "battery_id"),
    @Index(name = "idx_telemetry_time", columnList = "recorded_at")
})
public class TelemetryEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "battery_id", nullable = false)
    private Long batteryId;

    @Column(name = "battery_code", length = 64)
    private String batteryCode;

    private Double voltage;

    private Double temperature;

    @Column(name = "cycle_count")
    private Integer cycleCount;

    @Column(name = "alarm_code", length = 32)
    private String alarmCode;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getBatteryId() { return batteryId; }
    public void setBatteryId(Long batteryId) { this.batteryId = batteryId; }
    public String getBatteryCode() { return batteryCode; }
    public void setBatteryCode(String batteryCode) { this.batteryCode = batteryCode; }
    public Double getVoltage() { return voltage; }
    public void setVoltage(Double voltage) { this.voltage = voltage; }
    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
    public Integer getCycleCount() { return cycleCount; }
    public void setCycleCount(Integer cycleCount) { this.cycleCount = cycleCount; }
    public String getAlarmCode() { return alarmCode; }
    public void setAlarmCode(String alarmCode) { this.alarmCode = alarmCode; }
    public Instant getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }
    public Instant getCreatedAt() { return createdAt; }
}
