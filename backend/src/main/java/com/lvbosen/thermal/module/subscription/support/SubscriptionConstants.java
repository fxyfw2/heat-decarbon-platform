package com.lvbosen.thermal.module.subscription.support;

/**
 * 报表订阅常量：审计动作、发送状态与参数键。
 *
 * <p>重试参数沿用骨架票预置的 {@code report.retry.*}，不再新增同义键；定时扫描的
 * 补发宽限窗口是本票新增参数，挂在同一 {@code report} 分组下。</p>
 */
public final class SubscriptionConstants {

    public static final String LOG_MODULE = "报表订阅";

    public static final String ACTION_CREATE = "创建订阅";

    public static final String ACTION_UPDATE = "编辑订阅";

    public static final String ACTION_DELETE = "删除订阅";

    public static final String ACTION_TOGGLE = "订阅启停";

    public static final String ACTION_SEND = "订阅发送";

    /**
     * 发送最终失败时写一条站内提醒审计；页面提示条读取发送日志的失败记录。
     */
    public static final String ACTION_REMINDER = "订阅发送失败提醒";

    public static final String STATUS_SUCCESS = "SUCCESS";

    public static final String STATUS_FAIL = "FAIL";

    /**
     * 失败后重试次数，默认 2 次（即最多 3 次投递）。
     */
    public static final String PARAM_RETRY_TIMES = "report.retry.times";

    /**
     * 两次投递之间的等待秒数，默认 1 秒；为避免请求长时间阻塞，代码内上限 10 秒。
     */
    public static final String PARAM_RETRY_INTERVAL_SECONDS = "report.retry.interval.seconds";

    /**
     * 定时扫描的补发宽限分钟数，默认 10；超过窗口的时点不补发。
     */
    public static final String PARAM_GRACE_MINUTES = "report.schedule.grace.minutes";

    public static final int DEFAULT_RETRY_TIMES = 2;

    public static final int DEFAULT_RETRY_INTERVAL_SECONDS = 1;

    /**
     * 同步重试的等待上限；参数误配为分钟级时按上限截断，避免阻塞请求线程。
     */
    public static final int MAX_RETRY_INTERVAL_SECONDS = 10;

    public static final int DEFAULT_GRACE_MINUTES = 10;

    /**
     * 站内提醒读取最近几天的最终失败日志。
     */
    public static final int REMINDER_DAYS = 7;

    public static final int REMINDER_LIMIT = 5;

    private SubscriptionConstants() {
    }
}
