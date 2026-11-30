package com.lvbosen.thermal.module.device.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 设备台账：热泵、电锅炉、循环泵、蓄热罐等物理设备。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dev_device")
public class DevDevice extends BaseEntity {

    private String deviceCode;

    private String deviceName;

    private Long typeId;

    private String model;

    private LocalDate installDate;

    private LocalDate commissionDate;

    /**
     * 额定功率（kW）。
     */
    private BigDecimal ratedPower;

    /**
     * 额定容量，单位随设备类型而定。
     */
    private BigDecimal ratedCapacity;

    /**
     * 归属分区：G / H / COMMON。
     */
    private String areaCode;

    private String location;

    /**
     * 运行状态：RUNNING / STOPPED / MAINTENANCE。
     */
    private String runStatus;

    private Integer designLifeYears;

    private String remark;
}
