package com.battery.passport.service;

import com.battery.passport.domain.audit.EventType;
import com.battery.passport.domain.battery.BatteryPack;
import com.battery.passport.domain.passport.DigitalPassport;
import com.battery.passport.domain.passport.PassportStatus;
import com.battery.passport.domain.passport.PassportVersion;
import com.battery.passport.repository.DigitalPassportRepository;
import com.battery.passport.repository.PassportVersionRepository;
import com.battery.passport.service.dto.UpdatePassportRequest;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;

@Service
@Transactional
public class PassportService {

    private final DigitalPassportRepository passportRepository;
    private final PassportVersionRepository versionRepository;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public PassportService(DigitalPassportRepository passportRepository,
                           PassportVersionRepository versionRepository,
                           AuditService auditService,
                           ObjectMapper objectMapper) {
        this.passportRepository = passportRepository;
        this.versionRepository = versionRepository;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    public DigitalPassport createForBattery(BatteryPack battery) {
        DigitalPassport passport = new DigitalPassport();
        passport.setBattery(battery);
        passport.setPassportNo("PP-" + battery.getCode());
        passport.setStatus(PassportStatus.DRAFT);
        DigitalPassport saved = passportRepository.save(passport);

        auditService.record(battery, EventType.PASSPORT_CREATED,
                "护照初始化: " + saved.getPassportNo(), "system");

        return saved;
    }

    @Transactional(readOnly = true)
    public DigitalPassport getByBatteryId(Long batteryId) {
        return passportRepository.findByBatteryId(batteryId)
                .orElseThrow(() -> new EntityNotFoundException("护照不存在, batteryId: " + batteryId));
    }

    @Transactional(readOnly = true)
    public DigitalPassport getByPassportNo(String passportNo) {
        return passportRepository.findByPassportNo(passportNo)
                .orElseThrow(() -> new EntityNotFoundException("护照不存在: " + passportNo));
    }

    public DigitalPassport updateExternalRef(Long batteryId, UpdatePassportRequest req) {
        DigitalPassport passport = getByBatteryId(batteryId);

        // Record version change
        try {
            String changes = objectMapper.writeValueAsString(
                    java.util.Map.of("externalRef", passport.getExternalRef() != null ? passport.getExternalRef() : "", "newExternalRef", req.externalRef() != null ? req.externalRef() : ""));
            PassportVersion version = new PassportVersion();
            version.setPassport(passport);
            version.setFieldChanges(changes);
            version.setChangedBy(req.changedBy());
            version.setReason(req.reason());
            versionRepository.save(version);
        } catch (Exception e) {
            throw new RuntimeException("Failed to record passport version", e);
        }

        passport.setExternalRef(req.externalRef());
        passport.setVersion(passport.getVersion() + 1);

        auditService.record(passport.getBattery(), EventType.PASSPORT_UPDATED,
                "外部编号更新: " + req.externalRef(), req.changedBy());

        return passportRepository.save(passport);
    }

    public DigitalPassport activate(Long batteryId) {
        DigitalPassport passport = getByBatteryId(batteryId);
        passport.setStatus(PassportStatus.ACTIVE);
        return passportRepository.save(passport);
    }
}
