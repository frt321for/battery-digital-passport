package com.battery.passport.repository;

import com.battery.passport.domain.passport.PassportVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PassportVersionRepository extends JpaRepository<PassportVersion, Long> {

    List<PassportVersion> findByPassportIdOrderByCreatedAtDesc(Long passportId);
}
