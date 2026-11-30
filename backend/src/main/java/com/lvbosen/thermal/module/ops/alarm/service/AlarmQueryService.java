package com.lvbosen.thermal.module.ops.alarm.service;

import com.lvbosen.thermal.common.api.PageResult;
import com.lvbosen.thermal.module.ops.alarm.dto.AlarmQuery;
import com.lvbosen.thermal.module.ops.alarm.dto.AlarmSuppressQuery;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmCountVO;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmRecordVO;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmStatsVO;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmSuppressVO;

/**
 * 告警查询服务。
 */
public interface AlarmQueryService {

    /**
     * 统计未处理且未被有效抑制的告警数。
     */
    AlarmCountVO countUnprocessed();

    /**
     * 报警记录页六项统计卡。
     */
    AlarmStatsVO stats();

    /**
     * 实时告警：未处理或处理中，且未被生效期内的抑制规则覆盖。
     */
    PageResult<AlarmRecordVO> pageRealtime(AlarmQuery query);

    /**
     * 历史列表：全部告警，含已处理、已忽略与已抑制记录。
     */
    PageResult<AlarmRecordVO> pageHistory(AlarmQuery query);

    /**
     * 抑制列表。
     */
    PageResult<AlarmSuppressVO> pageSuppressions(AlarmSuppressQuery query);
}
