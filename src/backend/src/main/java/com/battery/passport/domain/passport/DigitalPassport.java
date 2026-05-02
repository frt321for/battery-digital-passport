package com.battery.passport.domain.passport;

import com.battery.passport.common.BaseEntity;
import com.battery.passport.domain.battery.BatteryPack;
import jakarta.persistence.*;

@Entity
@Table(name = "digital_passport")
public class DigitalPassport extends BaseEntity {

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "battery_id", nullable = false, unique = true)
    private BatteryPack battery;

    @Column(name = "passport_no", nullable = false, unique = true, length = 64)
    private String passportNo;

    @Column(nullable = false)
    private int version = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private PassportStatus status = PassportStatus.DRAFT;

    @Column(name = "external_ref", length = 128)
    private String externalRef;

    public BatteryPack getBattery() { return battery; }
    public void setBattery(BatteryPack battery) { this.battery = battery; }

    public String getPassportNo() { return passportNo; }
    public void setPassportNo(String passportNo) { this.passportNo = passportNo; }

    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }

    public PassportStatus getStatus() { return status; }
    public void setStatus(PassportStatus status) { this.status = status; }

    public String getExternalRef() { return externalRef; }
    public void setExternalRef(String externalRef) { this.externalRef = externalRef; }
}
