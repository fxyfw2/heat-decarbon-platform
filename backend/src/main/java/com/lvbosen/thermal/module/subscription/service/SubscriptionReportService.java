package com.lvbosen.thermal.module.subscription.service;

import com.lvbosen.thermal.module.subscription.entity.MsgSubscription;
import com.lvbosen.thermal.module.subscription.support.ReportDocument;

/**
 * 订阅报表内容生成：按模板复用对应页面的查询服务，保证邮件与页面同源。
 */
public interface SubscriptionReportService {

    /**
     * 按订阅的模板、周期与当前日期生成报表文档。
     */
    ReportDocument build(MsgSubscription subscription);
}
