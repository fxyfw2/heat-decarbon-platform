package com.lvbosen.thermal.module.dispatch.support;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.module.system.entity.SysParam;
import com.lvbosen.thermal.module.system.mapper.SysParamMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 优化调度参数读取。
 *
 * <p>容量、效率、COP 与蒸汽焓值属于可调整的算法参数，统一从 {@code sys_param} 读取；
 * 参数缺失或不是合法数字时回退代码默认值并记 WARN，不阻断页面。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DispatchParamReader {

    private final SysParamMapper sysParamMapper;

    /**
     * 读取全部调度参数，键集合与 {@link DispatchConstants#PARAM_KEYS} 一致，不会出现空值。
     */
    public Map<String, BigDecimal> loadAll() {
        Map<String, String> rawValues = new HashMap<>();
        for (SysParam param : sysParamMapper.selectList(
                Wrappers.<SysParam>lambdaQuery().in(SysParam::getParamKey, DispatchConstants.PARAM_KEYS))) {
            rawValues.put(param.getParamKey(), param.getParamValue());
        }
        Map<String, BigDecimal> values = new HashMap<>();
        for (String key : DispatchConstants.PARAM_KEYS) {
            values.put(key, parse(key, rawValues.get(key)));
        }
        return values;
    }

    /**
     * 读取单个参数，供只依赖蒸汽焓值的预测任务使用。
     */
    public BigDecimal load(String key) {
        SysParam param = sysParamMapper.selectOne(
                Wrappers.<SysParam>lambdaQuery().eq(SysParam::getParamKey, key).last("LIMIT 1"));
        return parse(key, param == null ? null : param.getParamValue());
    }

    private BigDecimal parse(String key, String raw) {
        String fallback = DispatchConstants.PARAM_DEFAULTS.get(key);
        String effective = raw == null || raw.isBlank() ? fallback : raw;
        try {
            return new BigDecimal(effective);
        } catch (NumberFormatException ex) {
            log.warn("优化调度参数不是合法数字，使用默认值：key={}, value={}, default={}", key, effective, fallback);
            return new BigDecimal(fallback);
        }
    }
}
