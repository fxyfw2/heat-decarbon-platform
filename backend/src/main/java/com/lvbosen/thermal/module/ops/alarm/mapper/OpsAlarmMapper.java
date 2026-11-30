package com.lvbosen.thermal.module.ops.alarm.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 告警数据访问。
 * <p>本票只提供顶部铃铛所需的未处理计数；告警列表、确认、抑制等读写由告警记录票补齐。</p>
 */
@Mapper
public interface OpsAlarmMapper {

    /**
     * 统计未处理且未被抑制的告警数。空表返回 0，不返回 null。
     */
    @Select("SELECT COUNT(*) FROM ops_alarm WHERE deleted = 0 AND suppressed = 0 AND status = 'UNHANDLED'")
    long countUnprocessed();
}
