package com.lvbosen.thermal.module.dispatch.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 策略下发记录展示项：操作人、时间与执行结果。
 */
@Data
@Schema(description = "策略下发记录")
public class StrategyIssueVO {

    @Schema(description = "记录主键")
    private Long id;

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

    @Schema(description = "结果说明", example = "已下发至控制系统，等待执行回执")
    private String message;
}
