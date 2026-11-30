package com.lvbosen.thermal.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 消息发送日志：结算单邮件等投递动作的收件人、状态与失败原因。
 *
 * <p>{@code subscription_id} 预留给报表订阅；结算单发送时为空，订阅名称快照记录单据编号。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("msg_send_log")
public class MsgSendLog extends BaseEntity {

    private Long subscriptionId;

    private String subscriptionName;

    private String channel;

    private LocalDateTime sendTime;

    /**
     * SUCCESS / FAIL。
     */
    private String status;

    private Integer receiverCount;

    private String detail;

    private Integer retryCount;

    private String failReason;
}
