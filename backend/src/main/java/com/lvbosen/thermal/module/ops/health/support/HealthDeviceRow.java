package com.lvbosen.thermal.module.ops.health.support;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 健康评估与设备台账的联合行，供列表与详情查询使用。
 */
@Data
public class HealthDeviceRow {

    private Long id;

    private Long deviceId;

    private LocalDate assessDate;

    private BigDecimal healthScore;

    private BigDecimal efficiencyCurrent;

    private BigDecimal efficiencyRated;

    private BigDecimal runningHours;

    private Integer startStopCount;

    private BigDecimal vibration;

    private BigDecimal currentValue;

    private BigDecimal remainingLifeYears;

    private String suggestion;

    private Integer lowScoreWarning;

    private String assessDetail;

    private String deviceCode;

    private String deviceName;

    private String model;

    private LocalDate installDate;

    private LocalDate commissionDate;

    private Integer designLifeYears;

    private String runStatus;

    private String location;

    private Long typeId;

    private String typeCode;

    private String typeName;

    public HealthFeature toFeature() {
        return new HealthFeature(runningHours, startStopCount == null ? 0 : startStopCount,
                efficiencyCurrent, efficiencyRated, vibration, currentValue);
    }
}
