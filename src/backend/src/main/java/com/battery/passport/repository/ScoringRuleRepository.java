package com.battery.passport.repository;

import com.battery.passport.domain.scoring.ScoringRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScoringRuleRepository extends JpaRepository<ScoringRule, Long> {

    List<ScoringRule> findByEnabledTrue();

    List<ScoringRule> findByVersion(int version);
}
