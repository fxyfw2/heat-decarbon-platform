package com.lvbosen.thermal.module.dispatch.enums;

/**
 * 调度策略类型与固定设备标签。
 *
 * <p>六种类型对应设计文档 §5.3 的“谷段蓄热 / 峰段放热 / 热泵优先 / 电锅炉停运 /
 * 余热回收最大化 / 联合运行”。设备标签取设备台账名称，仅用于卡片展示，不参与计算。</p>
 */
public enum DispatchStrategyType {

    VALLEY_STORAGE("谷段蓄热", "高温热泵机组,电极蒸汽锅炉,蓄热水罐"),

    PEAK_RELEASE("峰段放热", "蓄热水罐,H 区板式换热器"),

    HEAT_PUMP_FIRST("热泵优先", "高温热泵机组"),

    BOILER_STOP("电锅炉停运", "电极蒸汽锅炉"),

    WASTE_HEAT_MAX("余热回收最大化", "余热回收机组,H 区板式换热器"),

    JOINT_OPERATION("联合运行", "蓄热水罐,电极蒸汽锅炉,高温热泵机组");

    private final String label;

    private final String deviceTags;

    DispatchStrategyType(String label, String deviceTags) {
        this.label = label;
        this.deviceTags = deviceTags;
    }

    public String getLabel() {
        return label;
    }

    public String getDeviceTags() {
        return deviceTags;
    }

    public String getCode() {
        return name();
    }
}
