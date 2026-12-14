package com.lvbosen.thermal.module.subscription.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 新建与编辑订阅的请求体；接收人为多人邮箱列表。
 */
@Data
@Schema(description = "订阅保存请求")
public class SubscriptionSaveRequest {

    @NotBlank(message = "订阅名称不能为空")
    @Size(max = 100, message = "订阅名称不能超过 100 个字符")
    @Schema(description = "订阅名称", example = "日报-运行总览")
    private String subscriptionName;

    @NotBlank(message = "请选择报表模板")
    @Schema(description = "报表模板：OVERVIEW / STEAM / EFFICIENCY / ENERGY_SHARING / CARBON / HEALTH",
            example = "OVERVIEW")
    private String templateCode;

    @NotBlank(message = "请选择发送周期")
    @Schema(description = "周期类型：DAILY / WEEKLY / MONTHLY / CRON", example = "DAILY")
    private String periodType;

    @Size(max = 64, message = "cron 表达式不能超过 64 个字符")
    @Schema(description = "自定义周期的 cron 表达式，periodType = CRON 时必填",
            example = "0 30 8 * * MON")
    private String cronExpr;

    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "发送时间格式为 HH:mm")
    @Schema(description = "发送时刻，periodType 非 CRON 时必填", example = "08:00")
    private String sendTime;

    @NotBlank(message = "请选择报表格式")
    @Schema(description = "报表格式：PDF / EXCEL", example = "PDF")
    private String format;

    @Schema(description = "是否启用，缺省启用", example = "true")
    private Boolean enabled = Boolean.TRUE;

    @NotEmpty(message = "请至少填写一个接收人邮箱")
    @Size(max = 50, message = "接收人不能超过 50 个")
    @Schema(description = "接收人邮箱列表", example = "[\"ops@likai.com\"]")
    private List<String> receivers = new ArrayList<>();

    @Size(max = 255, message = "备注不能超过 255 个字符")
    @Schema(description = "备注")
    private String remark;
}
