package com.lvbosen.thermal.module.subscription.service;

import com.lvbosen.thermal.common.api.PageResult;
import com.lvbosen.thermal.module.subscription.dto.SendLogQuery;
import com.lvbosen.thermal.module.subscription.vo.SendLogVO;
import com.lvbosen.thermal.module.subscription.vo.SubscriptionVO;

import java.util.List;

/**
 * 报表订阅查询：订阅列表、发送日志与失败提醒。
 */
public interface SubscriptionQueryService {

    /**
     * 全部未删除的订阅，按创建顺序返回，含接收人与最近发送结果。
     */
    List<SubscriptionVO> list();

    /**
     * 发送日志分页，支持按 SUCCESS / FAIL 筛选，按发送时间倒序。
     */
    PageResult<SendLogVO> pageLogs(SendLogQuery query);

    /**
     * 站内提醒：最近 7 天内订阅发送的最终失败记录，最多 5 条。
     */
    List<SendLogVO> reminders();
}
