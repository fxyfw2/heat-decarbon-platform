package com.lvbosen.thermal.module.analysis.run.service.impl;

import com.lvbosen.thermal.module.analysis.TimeGranularity;
import com.lvbosen.thermal.module.analysis.run.mapper.RunDataMapper;
import com.lvbosen.thermal.module.analysis.run.service.RunDataAggregationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;

/**
 * 运行数据聚合服务实现。
 *
 * <p>时粒度从测点历史值按小时汇总，日粒度由小时行累加，月粒度由日行累加，
 * 因此日值等于当日各小时之和、月值等于当月各日之和。聚合表是派生数据，
 * 重算前按粒度与时间范围物理删除再写入，避免唯一键冲突。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RunDataAggregationServiceImpl implements RunDataAggregationService {

    private final RunDataMapper runDataMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void aggregateDay(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();

        runDataMapper.deleteByRange(TimeGranularity.HOUR.name(), start, end);
        runDataMapper.insertHourly(start, end);
        runDataMapper.deleteByRange(TimeGranularity.DAY.name(), start, end);
        runDataMapper.insertDaily(start, end);
        log.debug("运行数据日聚合完成：date={}", date);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void aggregateMonth(YearMonth month) {
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();

        runDataMapper.deleteByRange(TimeGranularity.MONTH.name(), start, end);
        runDataMapper.insertMonthly(start, end);
        log.debug("运行数据月聚合完成：month={}", month);
    }
}
