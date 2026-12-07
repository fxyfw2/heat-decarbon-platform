package com.lvbosen.thermal.module.ops.health.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lvbosen.thermal.module.device.entity.DevDevice;
import com.lvbosen.thermal.module.device.entity.DevDeviceType;
import com.lvbosen.thermal.module.device.mapper.DevDeviceMapper;
import com.lvbosen.thermal.module.device.mapper.DevDeviceTypeMapper;
import com.lvbosen.thermal.module.ops.health.entity.OpsDeviceHealth;
import com.lvbosen.thermal.module.ops.health.entity.OpsHealthRule;
import com.lvbosen.thermal.module.ops.health.enums.HealthDeviceType;
import com.lvbosen.thermal.module.ops.health.mapper.OpsDeviceHealthMapper;
import com.lvbosen.thermal.module.ops.health.service.DeviceHealthAssessService;
import com.lvbosen.thermal.module.ops.health.support.HealthAssessDetail;
import com.lvbosen.thermal.module.ops.health.support.HealthAssessment;
import com.lvbosen.thermal.module.ops.health.support.HealthFeature;
import com.lvbosen.thermal.module.ops.health.support.HealthParamReader;
import com.lvbosen.thermal.module.ops.health.support.HealthRuleConfig;
import com.lvbosen.thermal.module.ops.health.support.HealthRuleDefaults;
import com.lvbosen.thermal.module.ops.health.support.HealthScoreCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 设备健康评估实现。
 *
 * <p>每日任务与启动补齐都调用本服务，按 {@code (device_id, assess_date)} 幂等覆盖。
 * 特征来源：运行时长按上次评估（无上次则按投运日期）至评估日的自然小时数累加；启停次数按
 * 设备类型日均启停率累加；效率、振动与电流取最近一次评估快照，首次评估时按额定值与役龄估算。
 * 设计文档要求的振动电流实测点尚未接入采集侧，本实现以快照与类型参考值替代（ADR-0013）。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceHealthAssessServiceImpl implements DeviceHealthAssessService {

    private static final double HOURS_PER_DAY = 24.0;

    private final OpsDeviceHealthMapper healthMapper;

    private final DevDeviceMapper deviceMapper;

    private final DevDeviceTypeMapper deviceTypeMapper;

    private final HealthParamReader paramReader;

    private final ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int assess(LocalDate assessDate) {
        LocalDate date = assessDate == null ? LocalDate.now() : assessDate;
        Map<Long, String> typeCodes = loadTypeCodes();
        if (typeCodes.isEmpty()) {
            return 0;
        }
        List<DevDevice> devices = deviceMapper.selectList(Wrappers.<DevDevice>lambdaQuery()
                .in(DevDevice::getTypeId, typeCodes.keySet())
                .orderByAsc(DevDevice::getId));
        Map<Long, OpsHealthRule> rules = paramReader.rulesByType();
        BigDecimal globalThreshold = paramReader.globalThreshold();
        int assessed = 0;
        for (DevDevice device : devices) {
            HealthDeviceType type = HealthDeviceType.fromCode(typeCodes.get(device.getTypeId()));
            if (type == null) {
                continue;
            }
            HealthRuleConfig config = paramReader.resolve(rules.get(device.getTypeId()), globalThreshold);
            OpsDeviceHealth baseline = baseline(device.getId(), date);
            HealthFeature feature = featureOf(device, baseline, date, type);
            HealthAssessment assessment = HealthScoreCalculator.assess(feature, config, device, type);
            OpsDeviceHealth entity = healthMapper.selectOne(Wrappers.<OpsDeviceHealth>lambdaQuery()
                    .eq(OpsDeviceHealth::getDeviceId, device.getId())
                    .eq(OpsDeviceHealth::getAssessDate, date)
                    .last("LIMIT 1"));
            boolean insert = entity == null;
            if (insert) {
                entity = new OpsDeviceHealth();
                entity.setDeviceId(device.getId());
                entity.setAssessDate(date);
            }
            fill(entity, feature, assessment);
            if (insert) {
                healthMapper.insert(entity);
            } else {
                healthMapper.updateById(entity);
            }
            assessed++;
        }
        log.info("设备健康评估完成：date={}, devices={}", date, assessed);
        return assessed;
    }

    /**
     * 只统计四个健康页设备类型的 ID；计量仪表、换热器与蓄热罐不参与健康评分。
     */
    private Map<Long, String> loadTypeCodes() {
        Map<Long, String> result = new HashMap<>();
        List<DevDeviceType> types = deviceTypeMapper.selectList(Wrappers.<DevDeviceType>lambdaQuery()
                .orderByAsc(DevDeviceType::getId));
        for (DevDeviceType type : types) {
            if (HealthDeviceType.fromCode(type.getTypeCode()) != null) {
                result.put(type.getId(), type.getTypeCode());
            }
        }
        return result;
    }

    /**
     * 上次评估行；若当天已存在评估且没有更早的行，则取当天行作为基线，保证重复执行不重复累加。
     */
    private OpsDeviceHealth baseline(Long deviceId, LocalDate date) {
        OpsDeviceHealth before = healthMapper.selectOne(Wrappers.<OpsDeviceHealth>lambdaQuery()
                .eq(OpsDeviceHealth::getDeviceId, deviceId)
                .lt(OpsDeviceHealth::getAssessDate, date)
                .orderByDesc(OpsDeviceHealth::getAssessDate)
                .orderByDesc(OpsDeviceHealth::getId)
                .last("LIMIT 1"));
        if (before != null) {
            return before;
        }
        return healthMapper.selectOne(Wrappers.<OpsDeviceHealth>lambdaQuery()
                .eq(OpsDeviceHealth::getDeviceId, deviceId)
                .eq(OpsDeviceHealth::getAssessDate, date)
                .last("LIMIT 1"));
    }

    private HealthFeature featureOf(DevDevice device, OpsDeviceHealth baseline,
                                   LocalDate assessDate, HealthDeviceType type) {
        long days;
        if (baseline != null && baseline.getAssessDate() != null) {
            days = Math.max(0, ChronoUnit.DAYS.between(baseline.getAssessDate(), assessDate));
        } else {
            LocalDate start = device.getCommissionDate() != null
                    ? device.getCommissionDate() : device.getInstallDate();
            days = start == null ? 1 : Math.max(1, ChronoUnit.DAYS.between(start, assessDate));
        }

        // 有基线时只在设备当前运行时累加；停机与检修设备不新增运行时长与启停次数。
        // 无基线时按投运至评估日的自然天数一次性估算，避免首次评估得到 0 小时的乐观分数。
        boolean running = isRunning(device);
        double runningHours = baseline != null && baseline.getRunningHours() != null
                ? baseline.getRunningHours().doubleValue()
                + (running ? days * HOURS_PER_DAY : 0)
                : days * HOURS_PER_DAY;
        int startStopCount = baseline != null && baseline.getStartStopCount() != null
                ? baseline.getStartStopCount()
                + (running ? (int) Math.round(days * HealthRuleDefaults.dailyStartRate(type)) : 0)
                : (int) Math.round(days * HealthRuleDefaults.dailyStartRate(type));

        BigDecimal rated = baseline != null && baseline.getEfficiencyRated() != null
                ? baseline.getEfficiencyRated() : HealthRuleDefaults.ratedEfficiency(type);
        BigDecimal efficiencyCurrent = baseline != null && baseline.getEfficiencyCurrent() != null
                ? baseline.getEfficiencyCurrent() : defaultEfficiency(device, type, assessDate, rated);
        BigDecimal vibration = baseline != null && baseline.getVibration() != null
                ? baseline.getVibration() : HealthRuleDefaults.defaultVibration(type);
        BigDecimal currentValue = baseline != null && baseline.getCurrentValue() != null
                ? baseline.getCurrentValue() : HealthRuleDefaults.defaultCurrentPercent();

        return new HealthFeature(
                BigDecimal.valueOf(runningHours).setScale(2, RoundingMode.HALF_UP),
                startStopCount,
                efficiencyCurrent,
                rated,
                vibration,
                currentValue
        );
    }

    /**
     * 首次评估没有实测效率时，按额定效率与役龄估算：每服役一年下降 1%，最低保留 60%。
     */
    private BigDecimal defaultEfficiency(DevDevice device, HealthDeviceType type,
                                         LocalDate assessDate, BigDecimal rated) {
        LocalDate start = device.getCommissionDate() != null
                ? device.getCommissionDate() : device.getInstallDate();
        double ageYears = start == null ? 0 : Math.max(0,
                ChronoUnit.DAYS.between(start, assessDate) / 365.25);
        double factor = Math.max(0.60, 1 - ageYears * 0.01);
        return rated.multiply(BigDecimal.valueOf(factor)).setScale(4, RoundingMode.HALF_UP);
    }

    private static boolean isRunning(DevDevice device) {
        return "RUNNING".equalsIgnoreCase(device.getRunStatus());
    }

    private void fill(OpsDeviceHealth entity, HealthFeature feature, HealthAssessment assessment) {
        entity.setHealthScore(assessment.healthScore());
        entity.setEfficiencyCurrent(feature.efficiencyCurrent());
        entity.setEfficiencyRated(feature.efficiencyRated());
        entity.setRunningHours(feature.runningHours());
        entity.setStartStopCount(feature.startStopCount());
        entity.setVibration(feature.vibration());
        entity.setCurrentValue(feature.currentValue());
        entity.setRemainingLifeYears(assessment.remainingLifeYears());
        entity.setSuggestion(assessment.suggestion());
        entity.setLowScoreWarning(assessment.lowScoreWarning() ? 1 : 0);
        entity.setAssessDetail(toDetailJson(assessment));
    }

    private String toDetailJson(HealthAssessment assessment) {
        try {
            return objectMapper.writeValueAsString(HealthAssessDetail.from(assessment.breakdown()));
        } catch (JsonProcessingException ex) {
            log.warn("健康评分明细序列化失败：deviceScore={}", assessment.healthScore(), ex);
            return null;
        }
    }
}
