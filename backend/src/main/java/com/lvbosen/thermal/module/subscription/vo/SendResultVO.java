package com.lvbosen.thermal.module.subscription.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 立即发送结果。
 */
@Data
@Schema(description = "订阅发送结果")
public class SendResultVO {

    @Schema(description = "订阅 ID", example = "1")
    private Long subscriptionId;

    @Schema(description = "订阅名称", example = "日报-运行总览")
    private String subscriptionName;

    @Schema(description = "是否发送成功", example = "true")
    private boolean success;

    @Schema(description = "实际接收人数", example = "2")
    private int receiverCount;

    @Schema(description = "已重试次数", example = "2")
    private int retryCount;

    @Schema(description = "发送时间")
    private LocalDateTime sendTime;

    @Schema(description = "失败原因，成功时为空")
    private String failReason;

    @Schema(description = "实际接收的邮箱列表")
    private List<String> receivers;
}
