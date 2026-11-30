package com.lvbosen.thermal.module.ops.alarm.service;

import com.lvbosen.thermal.module.ops.alarm.vo.AlarmCountVO;

/**
 * 告警查询服务。
 */
public interface AlarmQueryService {

    /**
     * 统计未处理且未被抑制的告警数。
     */
    AlarmCountVO countUnprocessed();
}
