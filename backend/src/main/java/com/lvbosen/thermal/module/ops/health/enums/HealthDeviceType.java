package com.lvbosen.thermal.module.ops.health.enums;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * 设备健康页覆盖的设备类型，与设计文档 §4.5.3 的四个筛选页签一一对应。
 *
 * <p>类型编码与 {@code dev_device_type.type_code} 一致；年度启停上限、振动参考值与效率单位
 * 是类型级评分常量，权重与低分阈值仍由 {@code ops_health_rule} 配置。</p>
 */
@Getter
public enum HealthDeviceType {

    HEAT_PUMP("HEAT_PUMP", "热泵", 120, new BigDecimal("3.50"), "COP"),
    BOILER("BOILER", "锅炉", 600, new BigDecimal("3.00"), "%"),
    CIRCULATOR("CIRCULATOR", "循环泵", 4000, new BigDecimal("4.50"), "%"),
    WASTE_HEAT("WASTE_HEAT", "余热回收", 400, new BigDecimal("4.00"), "%");

    private final String typeCode;

    /**
     * 页面筛选页签名称，与原型图“全部 / 热泵 / 锅炉 / 循环泵 / 余热回收”一致。
     */
    private final String tabLabel;

    /**
     * 设计寿命内允许的年度启停次数，用于计算启停分项。
     */
    private final int annualStartLimit;

    /**
     * 振动参考值（mm/s），超过参考值开始扣分。
     */
    private final BigDecimal vibrationReference;

    /**
     * 效率展示单位：热泵为 COP，其余为百分比。
     */
    private final String efficiencyUnit;

    HealthDeviceType(String typeCode, String tabLabel, int annualStartLimit,
                     BigDecimal vibrationReference, String efficiencyUnit) {
        this.typeCode = typeCode;
        this.tabLabel = tabLabel;
        this.annualStartLimit = annualStartLimit;
        this.vibrationReference = vibrationReference;
        this.efficiencyUnit = efficiencyUnit;
    }

    /**
     * 按设备类型编码匹配；空值或未知类型返回 {@code null}，由调用方决定拒绝还是跳过。
     */
    public static HealthDeviceType fromCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        String normalized = code.trim().toUpperCase(Locale.ROOT);
        for (HealthDeviceType type : values()) {
            if (type.typeCode.equals(normalized)) {
                return type;
            }
        }
        return null;
    }
}
