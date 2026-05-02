package com.battery.passport.domain.scoring;

public enum ScoringConclusion {
    RESALE,           // 可直接转售
    REPAIR,           // 需要翻修
    CASCADE,          // 适合梯次利用
    SCRAP,            // 必须报废
    MANUAL_REVIEW     // 需要人工复核
}
