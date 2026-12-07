package com.lvbosen.thermal.module.ops.health.support;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.module.ops.health.entity.OpsHealthRule;
import com.lvbosen.thermal.module.ops.health.mapper.OpsHealthRuleMapper;
import com.lvbosen.thermal.module.system.entity.SysParam;
import com.lvbosen.thermal.module.system.mapper.SysParamMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 健康评分参数读取。
 *
 * <p>权重与低分阈值优先取 {@code ops_health_rule}；同一类型存在多条启用规则时取 ID 最大的一条，
 * 规则缺失时回退代码默认值。全局低分阈值取 {@code sys_param.health.low.score.threshold}，
 * 参数缺失或非法时回退 70 分（ADR-0013）。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HealthParamReader {

    private final OpsHealthRuleMapper ruleMapper;

    private final SysParamMapper sysParamMapper;

    /**
     * 启用规则按设备类型 ID 索引；同类多规则时保留 ID 最大的一条。
     */
    public Map<Long, OpsHealthRule> rulesByType() {
        List<OpsHealthRule> rules = ruleMapper.selectList(Wrappers.<OpsHealthRule>lambdaQuery()
                .eq(OpsHealthRule::getEnabled, 1)
                .orderByDesc(OpsHealthRule::getId));
        Map<Long, OpsHealthRule> result = new LinkedHashMap<>();
        for (OpsHealthRule rule : rules) {
            result.putIfAbsent(rule.getDeviceTypeId(), rule);
        }
        return result;
    }

    /**
     * 参数表中的全局低分阈值，作为规则缺失时的兜底。
     */
    public BigDecimal globalThreshold() {
        SysParam param = sysParamMapper.selectOne(Wrappers.<SysParam>lambdaQuery()
                .eq(SysParam::getParamKey, HealthRuleDefaults.PARAM_LOW_SCORE_THRESHOLD)
                .last("LIMIT 1"));
        if (param == null || !StringUtils.hasText(param.getParamValue())) {
            return HealthRuleDefaults.LOW_SCORE_THRESHOLD;
        }
        try {
            BigDecimal value = new BigDecimal(param.getParamValue().trim());
            return value.compareTo(BigDecimal.ZERO) > 0 ? value : HealthRuleDefaults.LOW_SCORE_THRESHOLD;
        } catch (NumberFormatException ex) {
            log.warn("健康低分阈值不是合法数字，使用默认值：value={}", param.getParamValue());
            return HealthRuleDefaults.LOW_SCORE_THRESHOLD;
        }
    }

    /**
     * 把规则实体转换为计算配置；空规则使用代码默认值与全局阈值。
     */
    public HealthRuleConfig resolve(OpsHealthRule rule, BigDecimal globalThreshold) {
        if (rule == null) {
            return new HealthRuleConfig("默认健康评分规则",
                    HealthRuleDefaults.DEFAULT_RUNTIME_WEIGHT,
                    HealthRuleDefaults.DEFAULT_START_STOP_WEIGHT,
                    HealthRuleDefaults.DEFAULT_EFFICIENCY_WEIGHT,
                    HealthRuleDefaults.DEFAULT_VIBRATION_WEIGHT,
                    globalThreshold,
                    HealthRuleDefaults.DEFAULT_BASE_YEARS,
                    true);
        }
        BigDecimal threshold = rule.getLowScoreThreshold() == null
                || rule.getLowScoreThreshold().compareTo(BigDecimal.ZERO) <= 0
                ? globalThreshold : rule.getLowScoreThreshold();
        BigDecimal baseYears = rule.getRemainingLifeBaseYears() == null
                ? HealthRuleDefaults.DEFAULT_BASE_YEARS : rule.getRemainingLifeBaseYears();
        return new HealthRuleConfig(
                StringUtils.hasText(rule.getRuleName()) ? rule.getRuleName() : "健康评分规则",
                rule.getRuntimeWeight(),
                rule.getStartstopWeight(),
                rule.getEfficiencyWeight(),
                rule.getVibrationWeight(),
                threshold,
                baseYears,
                false
        );
    }
}
