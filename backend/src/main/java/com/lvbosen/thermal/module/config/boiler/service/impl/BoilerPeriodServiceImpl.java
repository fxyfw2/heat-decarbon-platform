package com.lvbosen.thermal.module.config.boiler.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.module.config.boiler.converter.BoilerPeriodConverter;
import com.lvbosen.thermal.module.config.boiler.dto.BoilerPeriodItem;
import com.lvbosen.thermal.module.config.boiler.entity.CfgBoilerPeriod;
import com.lvbosen.thermal.module.config.boiler.mapper.CfgBoilerPeriodMapper;
import com.lvbosen.thermal.module.config.boiler.service.BoilerPeriodService;
import com.lvbosen.thermal.module.config.boiler.vo.BoilerPeriodVO;
import com.lvbosen.thermal.module.system.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 电锅炉运行时段服务实现。
 * <p>时段以半开区间 [开始, 结束) 表达，开始晚于结束时视为跨零点并拆成两段参与重叠校验；
 * 因此 13:50-22:00 与 22:00-13:50 这类首尾相接的配置合法。</p>
 */
@Service
@RequiredArgsConstructor
public class BoilerPeriodServiceImpl implements BoilerPeriodService {

    private static final String LOG_MODULE = "电锅炉运行配置";
    private static final String ACTION_SAVE = "保存";
    private static final int MINUTES_PER_DAY = 24 * 60;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final CfgBoilerPeriodMapper boilerPeriodMapper;
    private final BoilerPeriodConverter boilerPeriodConverter;
    private final OperationLogService operationLogService;

    @Override
    public List<BoilerPeriodVO> listEffective() {
        List<CfgBoilerPeriod> entities = boilerPeriodMapper.selectList(
                Wrappers.<CfgBoilerPeriod>lambdaQuery()
                        .eq(CfgBoilerPeriod::getStatus, 1)
                        .orderByAsc(CfgBoilerPeriod::getSortNo)
                        .orderByAsc(CfgBoilerPeriod::getId));
        return boilerPeriodConverter.toVOList(entities);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<BoilerPeriodVO> save(List<BoilerPeriodItem> periods) {
        validate(periods);

        // 整份快照：旧行逻辑删除保留历史，新行按展示顺序写入
        boilerPeriodMapper.delete(Wrappers.<CfgBoilerPeriod>lambdaQuery());
        for (int i = 0; i < periods.size(); i++) {
            BoilerPeriodItem item = periods.get(i);
            CfgBoilerPeriod entity = new CfgBoilerPeriod();
            entity.setStartTime(item.getStartTime());
            entity.setEndTime(item.getEndTime());
            entity.setRunning(Boolean.TRUE.equals(item.getRunning()));
            entity.setSortNo(i + 1);
            entity.setStatus(1);
            boilerPeriodMapper.insert(entity);
        }

        operationLogService.recordSuccess(LOG_MODULE, ACTION_SAVE, describe(periods));
        return listEffective();
    }

    /**
     * 校验时段完整、起止不相同且互不重叠。
     * <p>重叠判断按半开区间进行：首尾相接（如 13:50-22:00 与 22:00-13:50）不计为冲突。
     * 前端 BoilerPeriodConfigView 以同一口径做提交前校验，修改规则时需同步。</p>
     */
    private void validate(List<BoilerPeriodItem> periods) {
        if (periods == null || periods.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "请至少保留一条运行时段");
        }

        List<TimeSegment> segments = new ArrayList<>(periods.size() + 1);
        for (int i = 0; i < periods.size(); i++) {
            BoilerPeriodItem item = periods.get(i);
            if (item == null || item.getStartTime() == null || item.getEndTime() == null) {
                throw new BusinessException(ErrorCode.PARAM_INVALID, "第 " + (i + 1) + " 条时段未填写完整");
            }
            int start = toMinutes(item.getStartTime());
            int end = toMinutes(item.getEndTime());
            if (start == end) {
                throw new BusinessException(ErrorCode.PARAM_INVALID,
                        "第 " + (i + 1) + " 条时段的开始与结束时间不能相同");
            }
            if (start < end) {
                segments.add(new TimeSegment(i, start, end));
            } else {
                // 跨零点时段拆成 [开始, 24:00) 与 [00:00, 结束) 两段参与比较
                segments.add(new TimeSegment(i, start, MINUTES_PER_DAY));
                segments.add(new TimeSegment(i, 0, end));
            }
        }

        for (int i = 0; i < segments.size(); i++) {
            for (int j = i + 1; j < segments.size(); j++) {
                TimeSegment first = segments.get(i);
                TimeSegment second = segments.get(j);
                if (first.rowIndex == second.rowIndex) {
                    continue;
                }
                if (first.start < second.end && second.start < first.end) {
                    int firstRow = Math.min(first.rowIndex, second.rowIndex) + 1;
                    int secondRow = Math.max(first.rowIndex, second.rowIndex) + 1;
                    throw new BusinessException(ErrorCode.PARAM_INVALID,
                            "第 " + firstRow + " 条与第 " + secondRow + " 条时段重叠，请调整");
                }
            }
        }
    }

    private int toMinutes(LocalTime time) {
        return time.getHour() * 60 + time.getMinute();
    }

    private String describe(List<BoilerPeriodItem> periods) {
        StringBuilder detail = new StringBuilder("共").append(periods.size()).append("条：");
        for (int i = 0; i < periods.size(); i++) {
            BoilerPeriodItem item = periods.get(i);
            if (i > 0) {
                detail.append("；");
            }
            detail.append(format(item.getStartTime()))
                    .append('-')
                    .append(format(item.getEndTime()))
                    .append(Boolean.TRUE.equals(item.getRunning()) ? " 运行" : " 停运");
        }
        return detail.toString();
    }

    private String format(LocalTime time) {
        return time == null ? "--" : time.format(TIME_FORMAT);
    }

    /**
     * 参与重叠校验的时间段，记录来源行号便于定位冲突行。
     */
    private record TimeSegment(int rowIndex, int start, int end) {
    }
}
