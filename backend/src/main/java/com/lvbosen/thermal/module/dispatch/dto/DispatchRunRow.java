package com.lvbosen.thermal.module.dispatch.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 运行数据小时行：负荷预测的历史样本与实测对比共用。
 */
@Data
public class DispatchRunRow {

    private LocalDate statDate;

    private Integer statHour;

    private BigDecimal heatSupplyGj;

    private BigDecimal gAreaFlowKg;

    private BigDecimal hAreaFlowKg;
}
