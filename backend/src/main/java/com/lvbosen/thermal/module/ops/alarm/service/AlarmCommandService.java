package com.lvbosen.thermal.module.ops.alarm.service;

import com.lvbosen.thermal.module.ops.alarm.dto.AlarmSuppressRequest;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmRecordVO;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmSuppressVO;

/**
 * 告警处置与抑制命令服务。
 */
public interface AlarmCommandService {

    /**
     * 确认告警：未处理 → 处理中，记录确认人与确认时间。
     */
    AlarmRecordVO confirm(Long id);

    /**
     * 忽略告警：未处理或处理中 → 已忽略，写入处理人与处理说明。
     */
    AlarmRecordVO ignore(Long id, String remark);

    /**
     * 新增抑制记录：单条告警或整台设备，按生效期屏蔽实时提醒。
     */
    AlarmSuppressVO createSuppression(AlarmSuppressRequest request);

    /**
     * 取消抑制记录，使仍活跃的告警恢复实时提醒。
     */
    void cancelSuppression(Long id);
}
