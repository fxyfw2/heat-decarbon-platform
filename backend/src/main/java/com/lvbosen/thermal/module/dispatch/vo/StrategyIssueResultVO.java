package com.lvbosen.thermal.module.dispatch.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 单条下发结果。
 */
@Data
@Schema(description = "策略下发结果")
public class StrategyIssueResultVO {

    @Schema(description = "策略 ID")
    private Long strategyId;

    @Schema(description = "策略名称", example = "谷段蓄热")
    private String strategyName;

    @Schema(description = "下发记录 ID；重复下发时为已有记录 ID")
    private Long issueId;

    @Schema(description = "下发方式编码：SINGLE / ALL", example = "SINGLE")
    private String issueType;

    @Schema(description = "下发方式名称", example = "单条下发")
    private String issueTypeLabel;

    @Schema(description = "下发人 ID")
    private Long issueBy;

    @Schema(description = "下发人姓名", example = "张值长")
    private String issueByName;

    @Schema(description = "下发时间", example = "2026-11-30 10:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime issueTime;

    @Schema(description = "执行结果编码：SUCCESS / FAIL", example = "SUCCESS")
    private String result;

    @Schema(description = "执行结果名称", example = "下发成功")
    private String resultLabel;

    @Schema(description = "结果说明")
    private String message;

    @Schema(description = "是否因策略已下发而跳过重复写入")
    private Boolean alreadyIssued;
}
