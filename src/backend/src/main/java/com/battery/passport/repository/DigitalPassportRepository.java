package com.battery.passport.repository;

import com.battery.passport.domain.passport.DigitalPassport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DigitalPassportRepository extends JpaRepository<DigitalPassport, Long> {

    Optional<DigitalPassport> findByBatteryId(Long batteryId);

    Optional<DigitalPassport> findByPassportNo(String passportNo);
}
