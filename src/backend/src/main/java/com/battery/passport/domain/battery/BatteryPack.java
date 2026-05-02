package com.battery.passport.domain.battery;

import com.battery.passport.common.BaseEntity;
import com.battery.passport.domain.batch.Batch;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "battery_pack")
public class BatteryPack extends BaseEntity {

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Column(name = "qr_code", length = 128)
    private String qrCode;

    @Column(length = 128)
    private String source;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "batch_id")
    private Batch batch;

    @Column(length = 64)
    private String model;

    @Column(name = "rated_capacity_ah")
    private Double ratedCapacityAh;

    @Column(length = 64)
    private String appearance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private BatteryStatus status = BatteryStatus.PENDING_ADMISSION;

    @Column(name = "admitted_at")
    private Instant admittedAt;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getQrCode() { return qrCode; }
    public void setQrCode(String qrCode) { this.qrCode = qrCode; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public Batch getBatch() { return batch; }
    public void setBatch(Batch batch) { this.batch = batch; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public Double getRatedCapacityAh() { return ratedCapacityAh; }
    public void setRatedCapacityAh(Double ratedCapacityAh) { this.ratedCapacityAh = ratedCapacityAh; }

    public String getAppearance() { return appearance; }
    public void setAppearance(String appearance) { this.appearance = appearance; }

    public BatteryStatus getStatus() { return status; }
    public void setStatus(BatteryStatus status) { this.status = status; }

    public Instant getAdmittedAt() { return admittedAt; }
    public void setAdmittedAt(Instant admittedAt) { this.admittedAt = admittedAt; }
}
