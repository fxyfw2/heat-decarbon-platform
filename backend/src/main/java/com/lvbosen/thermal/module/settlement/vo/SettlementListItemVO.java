package com.lvbosen.thermal.module.settlement.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 历史结算单列表行：只含主表摘要，不返回快照明细。
 */
@Data
@Schema(description = "历史结算单列表行")
public class SettlementListItemVO {

    @Schema(description = "单据 ID", example = "1")
    private Long id;

    @Schema(description = "单据编号", example = "NO.202611")
    private String settlementNo;

    @Schema(description = "所属月份 yyyy-MM", example = "2026-11")
    private String periodMonth;

    @Schema(description = "周期开始", example = "2026-11-01")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate periodStart;

    @Schema(description = "周期结束", example = "2026-11-30")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate periodEnd;

    @Schema(description = "项目名称快照")
    private String projectName;

    @Schema(description = "项目总收益（元）")
    private BigDecimal totalIncome;

    @Schema(description = "立民分成（元）")
    private BigDecimal ownerShare;

    @Schema(description = "绿执行分成（元）")
    private BigDecimal investorShare;

    @Schema(description = "总节约标煤（tce）")
    private BigDecimal totalSavingTce;

    @Schema(description = "总减排量（tCO2）")
    private BigDecimal totalReductionTco2;

    @Schema(description = "状态：OFFICIAL 已生成 / SENT 已发送", example = "SENT")
    private String status;

    @Schema(description = "状态文案", example = "已发送")
    private String statusLabel;

    @Schema(description = "生成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime generatedTime;

    @Schema(description = "邮件发送时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime emailSentTime;

    @Schema(description = "备注")
    private String remark;
}
