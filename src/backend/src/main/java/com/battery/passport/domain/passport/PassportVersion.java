package com.battery.passport.domain.passport;

import com.battery.passport.common.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "passport_version")
public class PassportVersion extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "passport_id", nullable = false)
    private DigitalPassport passport;

    @Column(name = "field_changes", nullable = false, columnDefinition = "TEXT")
    private String fieldChanges;

    @Column(name = "changed_by", length = 64)
    private String changedBy;

    @Column(length = 512)
    private String reason;

    public DigitalPassport getPassport() { return passport; }
    public void setPassport(DigitalPassport passport) { this.passport = passport; }

    public String getFieldChanges() { return fieldChanges; }
    public void setFieldChanges(String fieldChanges) { this.fieldChanges = fieldChanges; }

    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String changedBy) { this.changedBy = changedBy; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
