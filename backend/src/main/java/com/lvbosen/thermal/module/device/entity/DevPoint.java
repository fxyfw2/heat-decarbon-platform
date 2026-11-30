package com.lvbosen.thermal.module.device.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 测点定义：设备上的温度、压力、流量、功率、电量等采集点。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dev_point")
public class DevPoint extends BaseEntity {

    private String pointCode;

    private String pointName;

    private Long deviceId;

    /**
     * 测点类型：TEMP / PRESSURE / FLOW / POWER / ENERGY / HEAT / LEVEL / STATUS。
     */
    private String pointType;

    private String unit;

    /**
     * 采集周期（秒）。
     */
    private Integer collectCycleSec;

    /**
     * 采集地址（OPC UA / Modbus 点位）。
     */
    private String tagAddress;

    private BigDecimal minValue;

    private BigDecimal maxValue;

    private Integer sortNo;

    /**
     * 状态：1 启用，0 停用。
     */
    private Integer status;
}
