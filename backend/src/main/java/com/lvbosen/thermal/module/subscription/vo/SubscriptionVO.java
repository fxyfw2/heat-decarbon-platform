package com.lvbosen.thermal.module.subscription.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订阅列表行：配置、接收人与最近发送结果。
 */
@Data
@Schema(description = "报表订阅")
public class SubscriptionVO {

    @Schema(description = "订阅 ID", example = "1")
    private Long id;

    @Schema(description = "订阅名称", example = "日报-运行总览")
    private String subscriptionName;

    @Schema(description = "模板编码", example = "OVERVIEW")
    private String templateCode;

    @Schema(description = "模板名称", example = "运行总览")
    private String templateLabel;

    @Schema(description = "周期编码", example = "DAILY")
    private String periodType;

    @Schema(description = "周期文案，含发送时刻", example = "每日 08:00")
    private String periodLabel;

    @Schema(description = "cron 表达式，仅自定义周期有值", example = "0 30 8 * * MON")
    private String cronExpr;

    @Schema(description = "发送时刻 HH:mm", example = "08:00")
    private String sendTime;

    @Schema(description = "格式编码", example = "PDF")
    private String format;

    @Schema(description = "格式名称", example = "PDF")
    private String formatLabel;

    @Schema(description = "是否启用", example = "true")
    private boolean enabled;

    @Schema(description = "最近发送时间")
    private LocalDateTime lastSendTime;

    @Schema(description = "最近发送状态：SUCCESS / FAIL", example = "SUCCESS")
    private String lastSendStatus;

    @Schema(description = "最近发送状态名称", example = "成功")
    private String lastSendStatusLabel;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "接收人数", example = "3")
    private int receiverCount;

    @Schema(description = "接收人邮箱列表", example = "[\"ops@likai.com\"]")
    private List<String> receivers;
}
