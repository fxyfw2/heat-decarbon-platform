package com.lvbosen.thermal.module.analysis.energy.service.impl;

import com.lvbosen.thermal.module.analysis.energy.dto.EnergyAggregateRow;
import com.lvbosen.thermal.module.analysis.energy.mapper.TimeSharingEnergyMapper;
import com.lvbosen.thermal.module.analysis.energy.service.EnergyAggregationService;
import com.lvbosen.thermal.module.analysis.energy.support.EnergyConstants;
import com.lvbosen.thermal.module.analysis.energy.support.EnergyMath;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 分时能耗聚合服务实现。
 *
 * <p>日聚合直接从测点历史值按固定分时时段求和；月聚合从日聚合表汇总。
 * 系统总表（device_id = 0）由服务层对设备行求和后补写，保证总表与设备分项恒等。
 * 聚合表属于派生数据，重算前按日/月物理删除再写入，避免唯一键与逻辑删除行冲突。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EnergyAggregationServiceImpl implements EnergyAggregationService {

    private final TimeSharingEnergyMapper timeSharingEnergyMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void aggregateDay(LocalDate date) {
        List<EnergyAggregateRow> deviceRows = timeSharingEnergyMapper.aggregateDaily(
                date.atStartOfDay(), date.plusDays(1).atStartOfDay());
        List<EnergyAggregateRow> rows = withSystemTotal(deviceRows);

        timeSharingEnergyMapper.deleteDaily(date);
        for (EnergyAggregateRow row : rows) {
            timeSharingEnergyMapper.insertDaily(row);
        }
        log.debug("分时能耗日聚合完成：date={}, 设备行数={}, 写入行数={}", date, deviceRows.size(), rows.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void aggregateMonth(YearMonth month) {
        LocalDate start = month.atDay(1);
        LocalDate end = start.plusMonths(1);
        List<EnergyAggregateRow> deviceRows = timeSharingEnergyMapper.aggregateMonthly(start, end);
        List<EnergyAggregateRow> rows = withSystemTotal(deviceRows);

        timeSharingEnergyMapper.deleteMonthly(month.toString());
        for (EnergyAggregateRow row : rows) {
            timeSharingEnergyMapper.insertMonthly(row);
        }
        log.debug("分时能耗月聚合完成：month={}, 设备行数={}, 写入行数={}", month, deviceRows.size(), rows.size());
    }

    /**
     * 按时间桶补写系统总表行，五个分项分别求和。
     */
    private List<EnergyAggregateRow> withSystemTotal(List<EnergyAggregateRow> deviceRows) {
        Map<String, EnergyAggregateRow> totals = new LinkedHashMap<>();
        for (EnergyAggregateRow row : deviceRows) {
            EnergyAggregateRow total = totals.computeIfAbsent(row.getPeriod(), this::createSystemTotalRow);
            total.setSharpEnergy(total.getSharpEnergy().add(EnergyMath.nvl(row.getSharpEnergy())));
            total.setPeakEnergy(total.getPeakEnergy().add(EnergyMath.nvl(row.getPeakEnergy())));
            total.setFlatEnergy(total.getFlatEnergy().add(EnergyMath.nvl(row.getFlatEnergy())));
            total.setValleyEnergy(total.getValleyEnergy().add(EnergyMath.nvl(row.getValleyEnergy())));
            total.setDeepValleyEnergy(total.getDeepValleyEnergy().add(EnergyMath.nvl(row.getDeepValleyEnergy())));
        }

        List<EnergyAggregateRow> rows = new ArrayList<>(deviceRows.size() + totals.size());
        rows.addAll(deviceRows);
        rows.addAll(totals.values());
        return rows;
    }

    private EnergyAggregateRow createSystemTotalRow(String period) {
        EnergyAggregateRow row = new EnergyAggregateRow();
        row.setDeviceId(EnergyConstants.SYSTEM_TOTAL_DEVICE_ID);
        row.setDeviceName(EnergyConstants.SYSTEM_TOTAL_DEVICE_NAME);
        row.setPeriod(period);
        row.setSharpEnergy(BigDecimal.ZERO);
        row.setPeakEnergy(BigDecimal.ZERO);
        row.setFlatEnergy(BigDecimal.ZERO);
        row.setValleyEnergy(BigDecimal.ZERO);
        row.setDeepValleyEnergy(BigDecimal.ZERO);
        return row;
    }
}
