package com.lvbosen.thermal.module.subscription.support;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.module.system.entity.SysParam;
import com.lvbosen.thermal.module.system.mapper.SysParamMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 订阅发送策略参数。
 *
 * <p>参数取 {@code sys_param}，缺失、非数字或越界时回退默认值并记 WARN，
 * 避免一次误配置让定时任务整体失效。重试间隔按秒配置，同步重试最多等待 10 秒，
 * 防止 SMTP 长期不可用时把发送请求拖住。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SubscriptionSettings {

    private final SysParamMapper sysParamMapper;

    /**
     * 失败后的重试次数，取值 0 至 5。
     */
    public int retryTimes() {
        return intParam(SubscriptionConstants.PARAM_RETRY_TIMES,
                SubscriptionConstants.DEFAULT_RETRY_TIMES, 0, 5);
    }

    /**
     * 重试间隔毫秒数，参数单位为秒，取值 0 至 10 秒。
     */
    public long retryIntervalMillis() {
        int seconds = intParam(SubscriptionConstants.PARAM_RETRY_INTERVAL_SECONDS,
                SubscriptionConstants.DEFAULT_RETRY_INTERVAL_SECONDS, 0,
                SubscriptionConstants.MAX_RETRY_INTERVAL_SECONDS);
        return seconds * 1000L;
    }

    /**
     * 定时扫描的补发宽限分钟数，取值 1 至 1440。
     */
    public int graceMinutes() {
        return intParam(SubscriptionConstants.PARAM_GRACE_MINUTES,
                SubscriptionConstants.DEFAULT_GRACE_MINUTES, 1, 1440);
    }

    private int intParam(String key, int defaultValue, int min, int max) {
        String raw = rawValue(key);
        if (raw == null) {
            return defaultValue;
        }
        try {
            int value = Integer.parseInt(raw);
            int bounded = Math.max(min, Math.min(max, value));
            if (bounded != value) {
                log.warn("订阅参数越界，按边界值处理：key={}, value={}, bounded={}", key, value, bounded);
            }
            return bounded;
        } catch (NumberFormatException ex) {
            log.warn("订阅参数不是整数，回退默认值：key={}, value={}, default={}", key, raw, defaultValue);
            return defaultValue;
        }
    }

    private String rawValue(String key) {
        List<SysParam> params = sysParamMapper.selectList(Wrappers.<SysParam>lambdaQuery()
                .eq(SysParam::getParamKey, key));
        if (params.isEmpty() || params.get(0).getParamValue() == null) {
            return null;
        }
        String raw = params.get(0).getParamValue().trim();
        return raw.isEmpty() ? null : raw;
    }
}
