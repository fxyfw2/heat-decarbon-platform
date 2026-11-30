package com.lvbosen.thermal.module.system.service;

import java.util.List;

/**
 * 消息发送日志服务，供结算单邮件与后续报表订阅共用。
 */
public interface MessageSendLogService {

    /**
     * 记录一次邮件投递。
     *
     * @param scene            场景名称，例如“结算单 NO.202611”
     * @param receivers        实际投递的收件人
     * @param invalidReceivers 因格式不合法被跳过的地址
     * @param success          是否成功
     * @param failReason       失败原因，成功时传 null
     */
    void record(String scene, List<String> receivers, List<String> invalidReceivers,
                boolean success, String failReason);
}
