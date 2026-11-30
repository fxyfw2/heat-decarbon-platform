package com.lvbosen.thermal.module.ops.alarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.api.PageResult;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.module.ops.alarm.dto.AlarmQuery;
import com.lvbosen.thermal.module.ops.alarm.dto.AlarmSuppressQuery;
import com.lvbosen.thermal.module.ops.alarm.entity.OpsAlarm;
import com.lvbosen.thermal.module.ops.alarm.enums.AlarmLevel;
import com.lvbosen.thermal.module.ops.alarm.enums.AlarmStatus;
import com.lvbosen.thermal.module.ops.alarm.enums.AlarmType;
import com.lvbosen.thermal.module.ops.alarm.mapper.OpsAlarmMapper;
import com.lvbosen.thermal.module.ops.alarm.mapper.OpsAlarmSuppressMapper;
import com.lvbosen.thermal.module.ops.alarm.service.AlarmQueryService;
import com.lvbosen.thermal.module.ops.alarm.support.AlarmViewConverter;
import com.lvbosen.thermal.module.ops.alarm.support.AlarmVisibility;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmCountVO;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmRecordVO;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmStatsVO;
import com.lvbosen.thermal.module.ops.alarm.vo.AlarmSuppressVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/**
 * 告警查询服务实现。
 */
@Service
@RequiredArgsConstructor
public class AlarmQueryServiceImpl implements AlarmQueryService {

    private final OpsAlarmMapper alarmMapper;

    private final OpsAlarmSuppressMapper suppressMapper;

    @Override
    public AlarmCountVO countUnprocessed() {
        return new AlarmCountVO(alarmMapper.countUnprocessed());
    }

    @Override
    public AlarmStatsVO stats() {
        return alarmMapper.selectStats(LocalDate.now().atStartOfDay());
    }

    @Override
    public PageResult<AlarmRecordVO> pageRealtime(AlarmQuery query) {
        return pageRecords(query, true);
    }

    @Override
    public PageResult<AlarmRecordVO> pageHistory(AlarmQuery query) {
        return pageRecords(query, false);
    }

    @Override
    public PageResult<AlarmSuppressVO> pageSuppressions(AlarmSuppressQuery query) {
        IPage<AlarmSuppressVO> page = suppressMapper.selectSuppressPage(
                new Page<>(query.getPageNum(), query.getPageSize()), trimToNull(query.getDeviceName()));
        LocalDateTime now = LocalDateTime.now();
        page.getRecords().forEach(vo -> AlarmViewConverter.fillSuppression(vo, now));
        return PageResult.of(query.getPageNum(), query.getPageSize(), page.getTotal(), page.getRecords());
    }

    private PageResult<AlarmRecordVO> pageRecords(AlarmQuery query, boolean realtime) {
        validateRange(query);
        AlarmType type = parseEnum(AlarmType.class, query.getAlarmType(), "告警类型不合法");
        AlarmLevel level = parseEnum(AlarmLevel.class, query.getAlarmLevel(), "告警级别不合法");
        LambdaQueryWrapper<OpsAlarm> wrapper = Wrappers.lambdaQuery();
        wrapper.like(StringUtils.hasText(query.getDeviceName()),
                        OpsAlarm::getDeviceName, trimToNull(query.getDeviceName()))
                .eq(type != null, OpsAlarm::getAlarmType, type == null ? null : type.name())
                .eq(level != null, OpsAlarm::getAlarmLevel, level == null ? null : level.name())
                .ge(query.getStartDate() != null, OpsAlarm::getAlarmTime,
                        query.getStartDate() == null ? null : query.getStartDate().atStartOfDay())
                .lt(query.getEndDate() != null, OpsAlarm::getAlarmTime,
                        query.getEndDate() == null ? null : query.getEndDate().plusDays(1).atStartOfDay());
        if (realtime) {
            wrapper.in(OpsAlarm::getStatus, AlarmStatus.UNHANDLED.name(), AlarmStatus.PROCESSING.name())
                    .apply(AlarmVisibility.NOT_SUPPRESSED);
        }
        wrapper.orderByDesc(OpsAlarm::getAlarmTime).orderByDesc(OpsAlarm::getId);

        IPage<OpsAlarm> page = alarmMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        List<AlarmRecordVO> records = page.getRecords().stream()
                .map(AlarmViewConverter::toRecord)
                .toList();
        return PageResult.of(query.getPageNum(), query.getPageSize(), page.getTotal(), records);
    }

    private static void validateRange(AlarmQuery query) {
        if (query.getStartDate() != null && query.getEndDate() != null
                && query.getStartDate().isAfter(query.getEndDate())) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "开始日期不能晚于结束日期");
        }
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> type, String value, String message) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return Enum.valueOf(type, value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, message);
        }
    }

    private static String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
