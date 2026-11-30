package com.lvbosen.thermal.module.ops.alarm.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.common.security.SecurityUtils;
import com.lvbosen.thermal.module.device.entity.DevDevice;
import com.lvbosen.thermal.module.device.mapper.DevDeviceMapper;
import com.lvbosen.thermal.module.ops.alarm.dto.AlarmSuppressRequest;
import com.lvbosen.thermal.module.ops.alarm.entity.OpsAlarm;
import com.lvbosen.thermal.module.ops.alarm.entity.OpsAlarmSuppress;
import com.lvbosen.thermal.module.ops.alarm.enums.AlarmStatus;
import com.lvbosen.thermal.module.ops.alarm.enums.AlarmSuppressStatus;
import com.lvbosen.thermal.module.ops.alarm.mapper.OpsAlarmMapper;
import com.lvbosen.thermal.module.ops.alarm.mapper.OpsAlarmSuppressMapper;
import com.lvbosen.thermal.module.ops.alarm.service.AlarmCommandService;
import com.lvbosen.thermal.module.ops.alarm.support.AlarmViewConverter;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmRecordVO;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmSuppressVO;
import com.lvbosen.thermal.module.system.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 告警处置与抑制实现。
 *
 * <p>确认与忽略均使用条件更新：只有当前状态符合预期才会命中，重复点击或并发请求
 * 只有一次生效，未命中时按业务错误返回，不会把已处理的告警覆盖回处理中。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlarmCommandServiceImpl implements AlarmCommandService {

    private static final String LOG_MODULE = "设备运维";

    private static final String DEFAULT_IGNORE_REMARK = "人工忽略";

    private final OpsAlarmMapper alarmMapper;

    private final OpsAlarmSuppressMapper suppressMapper;

    private final DevDeviceMapper deviceMapper;

    private final OperationLogService operationLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AlarmRecordVO confirm(Long id) {
        Long userId = SecurityUtils.getUserId();
        LocalDateTime now = LocalDateTime.now();
        int updated = alarmMapper.update(null, Wrappers.<OpsAlarm>lambdaUpdate()
                .eq(OpsAlarm::getId, id)
                .eq(OpsAlarm::getStatus, AlarmStatus.UNHANDLED.name())
                .set(OpsAlarm::getStatus, AlarmStatus.PROCESSING.name())
                .set(OpsAlarm::getConfirmBy, userId)
                .set(OpsAlarm::getConfirmTime, now)
                .set(OpsAlarm::getUpdateBy, userId)
                .set(OpsAlarm::getUpdateTime, now));
        OpsAlarm alarm = alarmMapper.selectById(id);
        if (alarm == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "告警不存在");
        }
        if (updated == 0) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "仅未处理告警可以确认");
        }
        operationLogService.recordSuccess(LOG_MODULE, "确认告警", "告警 " + alarm.getAlarmNo());
        return AlarmViewConverter.toRecord(alarm);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AlarmRecordVO ignore(Long id, String remark) {
        Long userId = SecurityUtils.getUserId();
        LocalDateTime now = LocalDateTime.now();
        String handleRemark = StringUtils.hasText(remark) ? remark.trim() : DEFAULT_IGNORE_REMARK;
        int updated = alarmMapper.update(null, Wrappers.<OpsAlarm>lambdaUpdate()
                .eq(OpsAlarm::getId, id)
                .in(OpsAlarm::getStatus, AlarmStatus.UNHANDLED.name(), AlarmStatus.PROCESSING.name())
                .set(OpsAlarm::getStatus, AlarmStatus.IGNORED.name())
                .set(OpsAlarm::getHandleBy, userId)
                .set(OpsAlarm::getHandleTime, now)
                .set(OpsAlarm::getHandleRemark, handleRemark)
                .set(OpsAlarm::getUpdateBy, userId)
                .set(OpsAlarm::getUpdateTime, now));
        OpsAlarm alarm = alarmMapper.selectById(id);
        if (alarm == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "告警不存在");
        }
        if (updated == 0) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "该告警已处理或已忽略，不能重复忽略");
        }
        operationLogService.recordSuccess(LOG_MODULE, "忽略告警",
                "告警 " + alarm.getAlarmNo() + "，原因：" + handleRemark);
        return AlarmViewConverter.toRecord(alarm);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AlarmSuppressVO createSuppression(AlarmSuppressRequest request) {
        LocalDateTime now = LocalDateTime.now();
        if (!request.getEffectiveEnd().isAfter(request.getEffectiveStart())) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "抑制结束时间必须晚于开始时间");
        }
        if (!request.getEffectiveEnd().isAfter(now)) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "抑制结束时间必须晚于当前时间");
        }

        Long alarmId = request.getAlarmId();
        Long deviceId = request.getDeviceId();
        if (alarmId != null) {
            OpsAlarm alarm = alarmMapper.selectById(alarmId);
            if (alarm == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "告警不存在");
            }
            if (!AlarmStatus.UNHANDLED.name().equals(alarm.getStatus())
                    && !AlarmStatus.PROCESSING.name().equals(alarm.getStatus())) {
                throw new BusinessException(ErrorCode.BUSINESS_ERROR, "仅未处理或处理中的告警可以抑制");
            }
            deviceId = alarm.getDeviceId();
        } else if (deviceId != null) {
            DevDevice device = deviceMapper.selectById(deviceId);
            if (device == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "设备不存在");
            }
        } else {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "请选择抑制范围");
        }

        Long userId = SecurityUtils.getUserId();
        OpsAlarmSuppress entity = new OpsAlarmSuppress();
        entity.setDeviceId(deviceId);
        entity.setAlarmId(alarmId);
        entity.setSuppressReason(request.getSuppressReason().trim());
        entity.setEffectiveStart(request.getEffectiveStart());
        entity.setEffectiveEnd(request.getEffectiveEnd());
        entity.setStatus(AlarmSuppressStatus.ACTIVE.name());
        entity.setOperatorId(userId);
        suppressMapper.insert(entity);

        // 预约抑制尚未生效时不改告警留痕标记，避免历史列表提前显示“曾被抑制”。
        int marked = 0;
        if (!request.getEffectiveStart().isAfter(now)) {
            marked = alarmMapper.markSuppressed(alarmId, deviceId, userId);
        }
        AlarmSuppressVO vo = suppressMapper.selectViewById(entity.getId());
        if (vo == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "抑制记录读取失败");
        }
        AlarmViewConverter.fillSuppression(vo, now);
        operationLogService.recordSuccess(LOG_MODULE, "新增告警抑制",
                "范围 " + (alarmId == null ? "设备 " + deviceId : "告警 " + alarmId)
                        + "，原因：" + entity.getSuppressReason()
                        + "，生效 " + entity.getEffectiveStart() + " 至 " + entity.getEffectiveEnd());
        log.info("新增告警抑制：id={}, alarmId={}, deviceId={}, marked={}",
                entity.getId(), alarmId, deviceId, marked);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelSuppression(Long id) {
        OpsAlarmSuppress entity = suppressMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "抑制记录不存在");
        }
        if (!AlarmSuppressStatus.cancellable(entity.getStatus(), entity.getEffectiveEnd(),
                LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "该抑制记录已结束，无法取消");
        }
        int updated = suppressMapper.update(null, Wrappers.<OpsAlarmSuppress>lambdaUpdate()
                .eq(OpsAlarmSuppress::getId, id)
                .eq(OpsAlarmSuppress::getStatus, AlarmSuppressStatus.ACTIVE.name())
                .set(OpsAlarmSuppress::getStatus, AlarmSuppressStatus.CANCELLED.name())
                .set(OpsAlarmSuppress::getUpdateBy, SecurityUtils.getUserId())
                .set(OpsAlarmSuppress::getUpdateTime, LocalDateTime.now()));
        if (updated == 0) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "抑制状态已变化，请刷新后重试");
        }
        alarmMapper.clearStaleSuppressed(SecurityUtils.getUserId());
        operationLogService.recordSuccess(LOG_MODULE, "取消告警抑制", "抑制记录 " + id);
    }
}
