package com.lvbosen.thermal.module.settlement.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 结算单明细：一个系统一行，与快照 JSON 互为冗余。
 *
 * <p>热泵与电锅炉行保存五档电量与电费、合计电费与节费收益；管网行保存生产汽量与
 * 收益计算式，使用汽量、损耗比例与蒸汽单价写入 {@code detail_json}。明细用于归档与
 * 外部查询，单据页面展示仍读取主表快照。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_settlement_detail")
public class BizSettlementDetail extends BaseEntity {

    private Long settlementId;

    /**
     * HEAT_PUMP / BOILER / PIPE。
     */
    private String systemType;

    /**
     * GH / H。
     */
    private String areaScope;

    private BigDecimal heatSupplyGj;

    private BigDecimal steamOutputT;

    private BigDecimal pumpEnergy;

    private BigDecimal pumpFee;

    private BigDecimal sharpEnergy;

    private BigDecimal peakEnergy;

    private BigDecimal flatEnergy;

    private BigDecimal valleyEnergy;

    private BigDecimal deepValleyEnergy;

    private BigDecimal sharpFee;

    private BigDecimal peakFee;

    private BigDecimal flatFee;

    private BigDecimal valleyFee;

    private BigDecimal deepValleyFee;

    private BigDecimal electricityFee;

    private BigDecimal savingIncome;

    private String formulaDesc;

    private String coefficientDesc;

    private String detailJson;

    private Integer sortNo;
}
