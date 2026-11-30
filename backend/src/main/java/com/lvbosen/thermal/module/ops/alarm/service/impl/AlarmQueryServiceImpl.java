package com.lvbosen.thermal.module.ops.alarm.service.impl;

import com.lvbosen.thermal.module.ops.alarm.mapper.OpsAlarmMapper;
import com.lvbosen.thermal.module.ops.alarm.service.AlarmQueryService;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmCountVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 告警查询服务实现。
 */
@Service
@RequiredArgsConstructor
public class AlarmQueryServiceImpl implements AlarmQueryService {

    private final OpsAlarmMapper opsAlarmMapper;

    @Override
    public AlarmCountVO countUnprocessed() {
        return new AlarmCountVO(opsAlarmMapper.countUnprocessed());
    }
}
