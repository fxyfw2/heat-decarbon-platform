package com.lvbosen.thermal.module.ops.health.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.module.device.entity.DevDevice;
import com.lvbosen.thermal.module.ops.health.dto.HealthQuery;
import com.lvbosen.thermal.module.ops.health.entity.OpsDeviceHealth;
import com.lvbosen.thermal.module.ops.health.entity.OpsHealthRule;
import com.lvbosen.thermal.module.ops.health.enums.HealthBand;
import com.lvbosen.thermal.module.ops.health.enums.HealthDeviceType;
import com.lvbosen.thermal.module.ops.health.mapper.OpsDeviceHealthMapper;
import com.lvbosen.thermal.module.ops.health.service.DeviceHealthQueryService;
import com.lvbosen.thermal.module.ops.health.support.HealthAssessDetail;
import com.lvbosen.thermal.module.ops.health.support.HealthAssessment;
import com.lvbosen.thermal.module.ops.health.support.HealthDeviceRow;
import com.lvbosen.thermal.module.ops.health.support.HealthParamReader;
import com.lvbosen.thermal.module.ops.health.support.HealthRuleConfig;
import com.lvbosen.thermal.module.ops.health.support.HealthRuleDefaults;
import com.lvbosen.thermal.module.ops.health.support.HealthScoreCalculator;
import com.lvbosen.thermal.module.ops.health.support.HealthViewConverter;
import com.lvbosen.thermal.module.ops.health.vo.HealthDetailVO;
import com.lvbosen.thermal.module.ops.health.vo.HealthDeviceVO;
import com.lvbosen.thermal.module.ops.health.vo.HealthSummaryVO;
import com.lvbosen.thermal.module.ops.health.vo.HealthTrendVO;
import com.lvbosen.thermal.module.ops.workorder.service.WorkOrderQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 设备健康查询实现。
 *
 * <p>列表与统计共用“每台设备最新一次评估”的行集，按类型筛选后同时收窄，因此统计卡与列表行数一致。
 * 健康分是每日评估快照；分级与低分预警按当前规则的阈值重新判定，规则调整后无需等待下一次评估即可生效。
 * 评分构成优先读取评估时写入的 {@code assess_detail}，缺失或解析失败时按当前规则从特征快照重算。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceHealthQueryServiceImpl implements DeviceHealthQueryService {

    private final OpsDeviceHealthMapper healthMapper;

    private final HealthParamReader paramReader;

    private final WorkOrderQueryService workOrderQueryService;

    private final ObjectMapper objectMapper;

    @Override
    public HealthSummaryVO summary(HealthQuery query) {
        String typeCode = parseType(query == null ? null : query.getType());
        List<HealthDeviceRow> rows = healthMapper.selectLatestRows(typeCode);
        BigDecimal globalThreshold = paramReader.globalThreshold();
        Map<Long, OpsHealthRule> rules = paramReader.rulesByType();

        HealthSummaryVO vo = new HealthSummaryVO();
        vo.setLowScoreThreshold(globalThreshold);
        if (rows.isEmpty()) {
            return vo;
        }

        BigDecimal sum = BigDecimal.ZERO;
        LocalDate statDate = null;
        int lowScoreCount = 0;
        int maintenanceCount = 0;
        int greenCount = 0;
        int yellowCount = 0;
        int redCount = 0;
        for (HealthDeviceRow row : rows) {
            BigDecimal score = row.getHealthScore() == null ? BigDecimal.ZERO : row.getHealthScore();
            HealthRuleConfig config = configFor(row, rules, globalThreshold);
            sum = sum.add(score);
            if (score.compareTo(config.lowScoreThreshold()) < 0) {
                lowScoreCount++;
            }
            if (score.compareTo(HealthRuleDefaults.MAINTENANCE_THRESHOLD) < 0) {
                maintenanceCount++;
            }
            HealthBand band = HealthBand.of(score, config.lowScoreThreshold());
            switch (band) {
                case GREEN -> greenCount++;
                case YELLOW -> yellowCount++;
                case RED -> redCount++;
            }
            if (statDate == null || (row.getAssessDate() != null && row.getAssessDate().isAfter(statDate))) {
                statDate = row.getAssessDate();
            }
        }

        vo.setStatDate(statDate);
        vo.setAverageScore(sum.divide(BigDecimal.valueOf(rows.size()), 1, RoundingMode.HALF_UP));
        vo.setLowScoreCount(lowScoreCount);
        vo.setMaintenanceCount(maintenanceCount);
        vo.setDeviceTotal(rows.size());
        vo.setGreenCount(greenCount);
        vo.setYellowCount(yellowCount);
        vo.setRedCount(redCount);
        return vo;
    }

    @Override
    public List<HealthDeviceVO> list(HealthQuery query) {
        String typeCode = parseType(query == null ? null : query.getType());
        List<HealthDeviceRow> rows = healthMapper.selectLatestRows(typeCode);
        BigDecimal globalThreshold = paramReader.globalThreshold();
        Map<Long, OpsHealthRule> rules = paramReader.rulesByType();
        Map<Long, String> openOrders = workOrderQueryService.openHealthOrderNos();
        return rows.stream().map(row -> {
            HealthRuleConfig config = configFor(row, rules, globalThreshold);
            HealthAssessDetail detail = resolveDetail(row, config);
            return HealthViewConverter.toVO(row, config.lowScoreThreshold(),
                    detail == null ? null : detail.getDegradation(),
                    openOrders.get(row.getDeviceId()));
        }).toList();
    }

    @Override
    public HealthDetailVO detail(Long deviceId) {
        HealthDeviceRow row = healthMapper.selectLatestByDevice(deviceId);
        if (row == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "该设备暂无健康评估记录");
        }
        BigDecimal globalThreshold = paramReader.globalThreshold();
        Map<Long, OpsHealthRule> rules = paramReader.rulesByType();
        HealthRuleConfig config = configFor(row, rules, globalThreshold);
        HealthAssessDetail detail = resolveDetail(row, config);
        String openOrderNo = workOrderQueryService.findOpenHealthOrderNo(deviceId);
        List<HealthTrendVO> history = history(deviceId);
        return HealthViewConverter.toDetail(row, config.lowScoreThreshold(),
                detail == null ? null : detail.getDegradation(), openOrderNo, detail, config, history);
    }

    private List<HealthTrendVO> history(Long deviceId) {
        List<OpsDeviceHealth> entities = healthMapper.selectList(
                Wrappers.<OpsDeviceHealth>lambdaQuery()
                        .eq(OpsDeviceHealth::getDeviceId, deviceId)
                        .orderByDesc(OpsDeviceHealth::getAssessDate)
                        .orderByDesc(OpsDeviceHealth::getId)
                        .last("LIMIT " + HealthRuleDefaults.HISTORY_LIMIT));
        List<HealthTrendVO> history = new ArrayList<>(entities.size());
        for (int i = entities.size() - 1; i >= 0; i--) {
            history.add(HealthViewConverter.toTrendVO(entities.get(i)));
        }
        return history;
    }

    private HealthRuleConfig configFor(HealthDeviceRow row, Map<Long, OpsHealthRule> rules,
                                       BigDecimal globalThreshold) {
        return paramReader.resolve(rules.get(row.getTypeId()), globalThreshold);
    }

    /**
     * 优先读取评估时写入的评分构成；JSON 缺失、解析失败或字段不完整时按特征快照重算，
     * 保证详情页与预警卡始终有劣化描述。
     */
    private HealthAssessDetail resolveDetail(HealthDeviceRow row, HealthRuleConfig config) {
        HealthAssessDetail parsed = parseDetail(row.getAssessDetail());
        if (isComplete(parsed)) {
            return parsed;
        }
        HealthDeviceType type = HealthDeviceType.fromCode(row.getTypeCode());
        if (type == null) {
            return parsed;
        }
        DevDevice device = new DevDevice();
        device.setDesignLifeYears(row.getDesignLifeYears());
        HealthAssessment assessment = HealthScoreCalculator.assess(row.toFeature(), config, device, type);
        return HealthAssessDetail.from(assessment.breakdown());
    }

    private HealthAssessDetail parseDetail(String json) {
        if (!StringUtils.hasText(json)) {
            return null;
        }
        try {
            return objectMapper.readValue(json, HealthAssessDetail.class);
        } catch (JsonProcessingException ex) {
            log.warn("健康评分明细解析失败，按特征快照重算：{}", ex.getOriginalMessage());
            return null;
        }
    }

    private static boolean isComplete(HealthAssessDetail detail) {
        return detail != null
                && detail.getRuntimeScore() != null
                && detail.getStartStopScore() != null
                && detail.getEfficiencyScore() != null
                && detail.getVibrationScore() != null
                && StringUtils.hasText(detail.getDegradation());
    }

    private static String parseType(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        HealthDeviceType type = HealthDeviceType.fromCode(value);
        if (type == null) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "设备类型不合法");
        }
        return type.getTypeCode();
    }
}
