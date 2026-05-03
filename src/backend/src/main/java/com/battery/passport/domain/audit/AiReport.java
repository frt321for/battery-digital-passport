package com.battery.passport.domain.audit;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "ai_report")
public class AiReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long batteryId;

    @Column(length = 32)
    private String reportType;

    @Column(columnDefinition = "TEXT")
    private String content;

    private Instant createdAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getBatteryId() { return batteryId; }
    public void setBatteryId(Long batteryId) { this.batteryId = batteryId; }
    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
