package com.lvbosen.thermal.module.ops.alarm.support;

/**
 * 告警可见性 SQL 片段。
 *
 * <p>实时列表与顶部铃铛统一按“存在生效期覆盖当前时刻的抑制记录”判定，而不是只看
 * {@code ops_alarm.suppressed} 快照标记：抑制到期或被取消后，仍处于活跃状态的告警会
 * 自动回到实时列表，无需定时任务回写标记。</p>
 */
public final class AlarmVisibility {

    /**
     * 未被有效抑制的告警。调用方表名必须为 {@code ops_alarm}。
     */
    public static final String NOT_SUPPRESSED = """
            NOT EXISTS (
                SELECT 1
                FROM ops_alarm_suppress s
                WHERE s.deleted = 0
                  AND s.status = 'ACTIVE'
                  AND s.effective_start <= NOW()
                  AND s.effective_end >= NOW()
                  AND (s.alarm_id = ops_alarm.id
                       OR (s.alarm_id IS NULL AND s.device_id = ops_alarm.device_id))
            )
            """;

    private AlarmVisibility() {
    }
}
