package com.lvbosen.thermal.module.settlement.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 结算单主表：正式单据按月唯一，金额与快照在生成时固化。
 *
 * <p>唯一键 {@code (settlement_type, period_month)} 保证同月重复生成只保留一张单据；
 * {@code (settlement_type, period_start, period_end)} 同时约束整月区间。生成后仅允许更新
 * 状态与邮件发送时间，金额字段不再写入，避免后续改数覆盖历史单据。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_settlement")
public class BizSettlement extends BaseEntity {

    private String settlementNo;

    /**
     * RANGE 试算 / MONTH 月度正式，见 {@link com.lvbosen.thermal.module.settlement.enums.SettlementType}。
     */
    private String settlementType;

    /**
     * 正式单据所属月份 yyyy-MM；试算单为 null。
     */
    private String periodMonth;

    private LocalDate periodStart;

    private LocalDate periodEnd;

    private String projectName;

    private BigDecimal totalIncome;

    private BigDecimal ownerShare;

    private BigDecimal investorShare;

    private BigDecimal totalSavingTce;

    private BigDecimal totalReductionTco2;

    /**
     * DRAFT / OFFICIAL / SENT，见 {@link com.lvbosen.thermal.module.settlement.enums.SettlementStatus}。
     */
    private String status;

    /**
     * 单据版面快照，历史回查与邮件正文均以此为准。
     */
    private String snapshotJson;

    private Long generatedBy;

    private LocalDateTime generatedTime;

    private LocalDateTime emailSentTime;

    private String remark;
}
