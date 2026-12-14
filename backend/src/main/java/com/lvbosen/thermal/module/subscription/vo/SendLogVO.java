package com.lvbosen.thermal.module.subscription.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 发送日志行。
 */
@Data
@Schema(description = "报表发送日志")
public class SendLogVO {

    @Schema(description = "日志 ID", example = "1")
    private Long id;

    @Schema(description = "订阅 ID", example = "1")
    private Long subscriptionId;

    @Schema(description = "订阅名称快照", example = "日报-运行总览")
    private String subscriptionName;

    @Schema(description = "发送渠道", example = "EMAIL")
    private String channel;

    @Schema(description = "发送时间")
    private LocalDateTime sendTime;

    @Schema(description = "状态：SUCCESS / FAIL", example = "SUCCESS")
    private String status;

    @Schema(description = "状态名称", example = "成功")
    private String statusLabel;

    @Schema(description = "接收人数", example = "3")
    private int receiverCount;

    @Schema(description = "详情，含收件人与重试说明")
    private String detail;

    @Schema(description = "重试次数", example = "2")
    private int retryCount;

    @Schema(description = "失败原因，成功时为空")
    private String failReason;
}
