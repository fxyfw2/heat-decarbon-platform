package com.lvbosen.thermal.module.settlement.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 对账查询的结算单试算结果。
 *
 * <p>试算单不落库，`biz_settlement` 与 `biz_settlement_detail` 由对账结算票写入；
 * 本 VO 的字段与单据明细一一对应，便于正式单据复用同一结构生成快照。</p>
 */
@Data
@Schema(description = "结算单试算结果")
public class SettlementPreviewVO {

    @Schema(description = "项目名称快照", example = "立柏森（盐城工厂 H 区）热力能源项目")
    private String projectName;

    @Schema(description = "单据编号 NO.开始日期~结束日期", example = "NO.2026-08-01~2026-08-05")
    private String settlementNo;

    @Schema(description = "单据类型：RANGE 区间试算 / MONTH 月度正式", example = "RANGE")
    private String settlementType;

    @Schema(description = "单据名称", example = "月度收益结算单")
    private String sheetTitle;

    @Schema(description = "周期开始", example = "2026-08-01")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate periodStart;

    @Schema(description = "周期结束", example = "2026-08-05")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate periodEnd;

    @Schema(description = "展示用周期文案", example = "2026/08/01-2026/08/05")
    private String periodLabel;

    @Schema(description = "收益汇总")
    private SettlementSummaryVO summary;

    @Schema(description = "热泵系统节费计算")
    private SettlementHeatPumpVO heatPump;

    @Schema(description = "电锅炉系统节费计算")
    private SettlementBoilerVO boiler;

    @Schema(description = "管网系统节费计算")
    private SettlementPipeVO pipe;

    @Schema(description = "备注区逐日电价")
    private List<SettlementPriceDayVO> priceNotes;
}
