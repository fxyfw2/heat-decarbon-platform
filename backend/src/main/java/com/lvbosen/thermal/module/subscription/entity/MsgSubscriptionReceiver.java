package com.lvbosen.thermal.module.subscription.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 订阅接收人：一行一个邮箱，按 {@code sort_no} 回显。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("msg_subscription_receiver")
public class MsgSubscriptionReceiver extends BaseEntity {

    private Long subscriptionId;

    /**
     * 接收人姓名，可为空；页面只展示邮箱。
     */
    private String receiverName;

    private String receiverEmail;

    private Integer sortNo;
}
