package com.lvbosen.thermal.module.ops.alarm.support;

import com.lvbosen.thermal.module.ops.alarm.entity.OpsAlarm;
import com.lvbosen.thermal.module.ops.alarm.enums.AlarmLevel;
import com.lvbosen.thermal.module.ops.alarm.enums.AlarmStatus;
import com.lvbosen.thermal.module.ops.alarm.enums.AlarmSuppressStatus;
import com.lvbosen.thermal.module.ops.alarm.enums.AlarmType;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmRecordVO;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmSuppressVO;

import java.time.LocalDateTime;

/**
 * 告警实体到展示对象的转换：集中补齐枚举中文名与抑制范围，避免查询与命令服务各写一份。
 */
public final class AlarmViewConverter {

    private AlarmViewConverter() {
    }

    public static AlarmRecordVO toRecord(OpsAlarm alarm) {
        AlarmRecordVO vo = new AlarmRecordVO();
        vo.setId(alarm.getId());
        vo.setAlarmNo(alarm.getAlarmNo());
        vo.setDeviceId(alarm.getDeviceId());
        vo.setDeviceName(alarm.getDeviceName());
        vo.setAlarmContent(alarm.getAlarmContent());
        vo.setAlarmType(alarm.getAlarmType());
        vo.setAlarmTypeLabel(AlarmType.labelOf(alarm.getAlarmType()));
        vo.setAlarmLevel(alarm.getAlarmLevel());
        vo.setAlarmLevelLabel(AlarmLevel.labelOf(alarm.getAlarmLevel()));
        vo.setStatus(alarm.getStatus());
        vo.setStatusLabel(AlarmStatus.labelOf(alarm.getStatus()));
        vo.setTriggerValue(alarm.getTriggerValue());
        vo.setThresholdValue(alarm.getThresholdValue());
        vo.setAlarmTime(alarm.getAlarmTime());
        vo.setConfirmTime(alarm.getConfirmTime());
        vo.setHandleTime(alarm.getHandleTime());
        vo.setHandleRemark(alarm.getHandleRemark());
        vo.setSuppressed(alarm.getSuppressed() != null && alarm.getSuppressed() == 1);
        return vo;
    }

    /**
     * 补齐抑制记录的展示状态、范围与操作人占位。
     */
    public static void fillSuppression(AlarmSuppressVO vo, LocalDateTime now) {
        vo.setStatusLabel(AlarmSuppressStatus.labelOf(
                vo.getStatus(), vo.getEffectiveStart(), vo.getEffectiveEnd(), now));
        boolean alarmScope = vo.getAlarmId() != null;
        vo.setScope(alarmScope ? "ALARM" : "DEVICE");
        vo.setScopeLabel(alarmScope ? "本条告警" : "该设备全部告警");
        vo.setCancellable(AlarmSuppressStatus.cancellable(vo.getStatus(), vo.getEffectiveEnd(), now));
        if (vo.getOperatorName() == null || vo.getOperatorName().isBlank()) {
            vo.setOperatorName("--");
        }
    }
}
