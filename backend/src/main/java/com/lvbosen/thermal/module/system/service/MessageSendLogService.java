package com.lvbosen.thermal.module.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lvbosen.thermal.module.system.dto.SendLogDraft;
import com.lvbosen.thermal.module.system.entity.MsgSendLog;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息发送日志服务，供结算单邮件与报表订阅共用。
 *
 * <p>写入与读取都收敛在本服务，业务模块不直接操作 {@code msg_send_log}，
 * 避免同一张表出现多个所有者。</p>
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

    /**
     * 按完整草稿记录一次投递，支持订阅 ID、重试次数与补充说明。
     */
    void record(SendLogDraft draft);

    /**
     * 发送日志分页，按发送时间倒序；{@code status} 为空表示全部。
     */
    IPage<MsgSendLog> pageLogs(String status, long pageNum, long pageSize);

    /**
     * 最近一段时间内订阅发送的最终失败记录，用于站内提醒。
     */
    List<MsgSendLog> recentSubscriptionFailures(LocalDateTime since, int limit);
}
