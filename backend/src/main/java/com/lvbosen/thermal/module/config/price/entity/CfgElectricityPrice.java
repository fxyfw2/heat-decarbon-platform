package com.lvbosen.thermal.module.config.price.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 分时电价档案：按月份保存尖/峰/平/谷/深谷五段电价。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("cfg_electricity_price")
public class CfgElectricityPrice extends BaseEntity {

    /**
     * 生效月份，格式 yyyy-MM。
     */
    private String priceMonth;

    private BigDecimal sharpPrice;

    private BigDecimal peakPrice;

    private BigDecimal flatPrice;

    private BigDecimal valleyPrice;

    private BigDecimal deepValleyPrice;

    private LocalDate effectiveDate;

    /**
     * 状态：1 启用，0 停用。
     */
    private Integer status;

    private String remark;
}
