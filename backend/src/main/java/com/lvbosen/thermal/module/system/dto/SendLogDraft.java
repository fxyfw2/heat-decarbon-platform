package com.lvbosen.thermal.module.system.dto;

import java.util.List;

/**
 * 一次消息投递的日志草稿。
 *
 * <p>结算单邮件只填场景、收件人与结果，订阅报表另填订阅 ID、重试次数与补充说明。
 * 收件人明细由日志服务统一拼装，避免两个调用方出现不同的“详情”格式。</p>
 *
 * @param subscriptionId   订阅 ID；非订阅场景为空
 * @param scene            场景名称，例如“结算单 NO.202611”或订阅名称
 * @param receivers        实际投递的收件人
 * @param invalidReceivers 因格式不合法被跳过的地址
 * @param success          是否成功
 * @param retryCount       已重试次数
 * @param detailSuffix     追加到详情末尾的说明，可为空
 * @param failReason       失败原因，成功时传 null
 */
public record SendLogDraft(Long subscriptionId, String scene, List<String> receivers,
                           List<String> invalidReceivers, boolean success, int retryCount,
                           String detailSuffix, String failReason) {

    public SendLogDraft {
        receivers = List.copyOf(receivers);
        invalidReceivers = List.copyOf(invalidReceivers);
    }
}
