package com.lvbosen.thermal.module.dispatch.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 负荷预测记录：15 分钟粒度，按预测日期与来源区分。
 *
 * <p>{@code source} 为 {@code MODEL} 时表示规则模型输出，唯一键
 * {@code (forecast_date, forecast_time, source)} 保证同一天同一时点只有一条模型预测。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_load_forecast")
public class BizLoadForecast extends BaseEntity {

    private LocalDate forecastDate;

    private LocalDateTime forecastTime;

    /**
     * 热负荷（MW）。
     */
    private BigDecimal loadMw;

    /**
     * 温度修正输入（℃）；当前无气象源，保留为空。
     */
    private BigDecimal temperature;

    private String source;

    private String modelVersion;
}
