package com.battery.passport.service;

import com.battery.passport.domain.scoring.ScoringRecord;
import com.battery.passport.domain.scoring.ScoringRule;
import com.battery.passport.repository.ScoringRecordRepository;
import com.battery.passport.repository.ScoringRuleRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ScoringHistoryService {

    private final ScoringRecordRepository recordRepository;
    private final ScoringRuleRepository ruleRepository;

    public ScoringHistoryService(ScoringRecordRepository recordRepository,
                                 ScoringRuleRepository ruleRepository) {
        this.recordRepository = recordRepository;
        this.ruleRepository = ruleRepository;
    }

    /**
     * 获取评分记录及其当时使用的规则版本
     */
    public Map<String, Object> getScoringWithRules(Long recordId) {
        ScoringRecord record = recordRepository.findById(recordId)
                .orElseThrow(() -> new EntityNotFoundException("评分记录不存在: " + recordId));

        List<ScoringRule> rulesAtVersion = ruleRepository.findByVersion(record.getRuleVersion());

        return Map.of(
                "record", record,
                "rulesAtVersion", rulesAtVersion,
                "ruleVersion", record.getRuleVersion()
        );
    }

    /**
     * 获取电池包的完整评分历史
     */
    public List<ScoringRecord> getHistory(Long batteryId) {
        return recordRepository.findByBatteryIdOrderByCreatedAtDesc(batteryId);
    }
}
