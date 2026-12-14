package com.lvbosen.thermal.module.subscription.service;

import com.lvbosen.thermal.module.subscription.enums.SendTrigger;
import com.lvbosen.thermal.module.subscription.vo.SendResultVO;

/**
 * 订阅发送：生成报表、按策略重试、写发送日志并回写最近发送状态。
 */
public interface SubscriptionSendService {

    /**
     * 执行一次发送；收件人来自订阅接收人表，失败不抛异常而是返回失败结果。
     */
    SendResultVO send(Long subscriptionId, SendTrigger trigger);
}
