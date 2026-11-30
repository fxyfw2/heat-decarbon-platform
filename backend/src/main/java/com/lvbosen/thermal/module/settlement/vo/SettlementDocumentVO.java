package com.lvbosen.thermal.module.settlement.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 正式结算单：单据元信息 + 生成时固化的版面快照。
 */
@Data
@Schema(description = "正式结算单")
public class SettlementDocumentVO {

    @Schema(description = "单据 ID", example = "1")
    private Long id;

    @Schema(description = "所属月份 yyyy-MM", example = "2026-11")
    private String periodMonth;

    @Schema(description = "状态：OFFICIAL 已生成 / SENT 已发送", example = "OFFICIAL")
    private String status;

    @Schema(description = "状态文案", example = "已生成")
    private String statusLabel;

    @Schema(description = "生成时间", example = "2026-11-30 10:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime generatedTime;

    @Schema(description = "邮件发送时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime emailSentTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "单据版面快照，结构与对账试算一致")
    private SettlementPreviewVO sheet;
}
