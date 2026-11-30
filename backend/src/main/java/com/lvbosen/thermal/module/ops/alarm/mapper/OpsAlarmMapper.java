package com.lvbosen.thermal.module.ops.alarm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.ops.alarm.entity.OpsAlarm;
import com.lvbosen.thermal.module.ops.alarm.support.AlarmVisibility;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmStatsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

/**
 * 告警数据访问。
 */
@Mapper
public interface OpsAlarmMapper extends BaseMapper<OpsAlarm> {

    /**
     * 统计顶部铃铛所需的未处理告警数：未处理且未被有效抑制。
     */
    @Select("""
            SELECT COUNT(*)
            FROM ops_alarm
            WHERE deleted = 0
              AND status = 'UNHANDLED'
              AND """ + AlarmVisibility.NOT_SUPPRESSED)
    long countUnprocessed();

    /**
     * 六项统计卡，一次查询按条件计数；空表时全部返回 0。
     */
    @Select("""
            SELECT COALESCE(SUM(CASE WHEN status = 'HANDLED' AND handle_time >= #{dayStart}
                                    THEN 1 ELSE 0 END), 0) AS todayHandled,
                   COALESCE(SUM(CASE WHEN alarm_time >= #{dayStart}
                                    THEN 1 ELSE 0 END), 0) AS todayTotal,
                   COALESCE(SUM(CASE WHEN status = 'PROCESSING' AND confirm_time >= #{dayStart}
                                    THEN 1 ELSE 0 END), 0) AS todayProcessing,
                   COALESCE(SUM(CASE WHEN status = 'HANDLED'
                                    THEN 1 ELSE 0 END), 0) AS handled,
                   COUNT(*) AS total,
                   COALESCE(SUM(CASE WHEN status = 'PROCESSING'
                                    THEN 1 ELSE 0 END), 0) AS processing
            FROM ops_alarm
            WHERE deleted = 0
            """)
    AlarmStatsVO selectStats(@Param("dayStart") LocalDateTime dayStart);

    /**
     * 新增抑制后把匹配的活跃告警标记为已抑制；仅作留痕标记，实时可见性由抑制窗口判定。
     */
    @Update("""
            <script>
            UPDATE ops_alarm
            SET suppressed = 1,
                update_by = #{userId},
                update_time = NOW()
            WHERE deleted = 0
              AND status IN ('UNHANDLED', 'PROCESSING')
            <choose>
              <when test="alarmId != null">
                AND id = #{alarmId}
              </when>
              <otherwise>
                AND device_id = #{deviceId}
              </otherwise>
            </choose>
            </script>
            """)
    int markSuppressed(@Param("alarmId") Long alarmId, @Param("deviceId") Long deviceId,
                       @Param("userId") Long userId);

    /**
     * 取消抑制后回写标记：只清除已不被任何有效抑制覆盖的告警。
     */
    @Update("""
            UPDATE ops_alarm
            SET suppressed = 0,
                update_by = #{userId},
                update_time = NOW()
            WHERE deleted = 0
              AND suppressed = 1
              AND """ + AlarmVisibility.NOT_SUPPRESSED)
    int clearStaleSuppressed(@Param("userId") Long userId);
}
