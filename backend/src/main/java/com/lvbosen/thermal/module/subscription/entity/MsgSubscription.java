package com.lvbosen.thermal.module.subscription.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 报表订阅：报表模板、周期、格式、启停与最近发送结果。
 *
 * <p>接收人单独存 {@code msg_subscription_receiver}，一行一个邮箱；更新订阅时整份替换
 * 接收人行（旧行逻辑删除），保证页面回显与保存内容一致。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("msg_subscription")
public class MsgSubscription extends BaseEntity {

    private String subscriptionName;

    /**
     * 报表模板：OVERVIEW / STEAM / EFFICIENCY / ENERGY_SHARING / CARBON / HEALTH。
     */
    private String templateCode;

    /**
     * 周期类型：DAILY / WEEKLY / MONTHLY / CRON。
     */
    private String periodType;

    /**
     * 自定义周期的 cron 表达式；其余周期为空。
     */
    private String cronExpr;

    /**
     * 每日、每周、每月周期的发送时刻。
     */
    private LocalTime sendTime;

    /**
     * 报表格式：PDF / EXCEL。
     */
    private String format;

    /**
     * 是否启用；停用后不再参与定时扫描。
     */
    private Boolean enabled;

    private LocalDateTime lastSendTime;

    /**
     * 最近发送状态：SUCCESS / FAIL。
     */
    private String lastSendStatus;

    private String remark;
}
