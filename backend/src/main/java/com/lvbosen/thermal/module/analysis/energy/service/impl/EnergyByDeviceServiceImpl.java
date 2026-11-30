package com.lvbosen.thermal.module.analysis.energy.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.module.analysis.energy.EnergyGranularity;
import com.lvbosen.thermal.module.analysis.energy.dto.DeviceEnergyPeriodRow;
import com.lvbosen.thermal.module.analysis.energy.dto.DeviceEnergyValueRow;
import com.lvbosen.thermal.module.analysis.energy.dto.EnergyByDeviceFilter;
import com.lvbosen.thermal.module.analysis.energy.dto.EnergyByDeviceQuery;
import com.lvbosen.thermal.module.analysis.energy.mapper.DeviceEnergyMapper;
import com.lvbosen.thermal.module.analysis.energy.service.EnergyByDeviceService;
import com.lvbosen.thermal.module.analysis.energy.support.EnergyConstants;
import com.lvbosen.thermal.module.analysis.energy.support.EnergyMath;
import com.lvbosen.thermal.module.analysis.energy.support.EnergyRanges;
import com.lvbosen.thermal.module.analysis.energy.vo.EnergyByDeviceMatrixVO;
import com.lvbosen.thermal.module.analysis.energy.vo.EnergyByDeviceRowVO;
import com.lvbosen.thermal.module.analysis.energy.vo.EnergyDeviceColumnVO;
import com.lvbosen.thermal.module.device.mapper.DevDeviceMapper;
import com.lvbosen.thermal.module.device.vo.DeviceOptionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 能耗数据宽表查询实现。
 *
 * <p>宽表读取 {@code stat_device_energy}（时/日/月三种粒度），列来自设备与测点配置。
 * 空单元格补 0；末列系统总表由服务层对全部电表设备实时求和，不读取聚合表中的
 * 汇总行，确保“总表 = 各分表之和”。设备筛选只收窄列，总表口径始终覆盖全部电表。</p>
 */
@Service
@RequiredArgsConstructor
public class EnergyByDeviceServiceImpl implements EnergyByDeviceService {

    private static final DateTimeFormatter HOUR_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:00");
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");

    private final DeviceEnergyMapper deviceEnergyMapper;
    private final DevDeviceMapper devDeviceMapper;

    @Override
    public List<DeviceOptionVO> listDeviceOptions() {
        return devDeviceMapper.selectEnergyDeviceOptions();
    }

    @Override
    public EnergyByDeviceMatrixVO page(EnergyByDeviceQuery query) {
        EnergyRanges.validate(query.getStartDate(), query.getEndDate(), query.getGranularity());
        EnergyGranularity granularity = EnergyRanges.normalize(query.getGranularity());
        List<DeviceOptionVO> meters = devDeviceMapper.selectEnergyDeviceOptions();
        List<EnergyDeviceColumnVO> columns = buildColumns(meters, query.getDeviceId());
        TimeRange range = rangeOf(query.getStartDate(), query.getEndDate(), granularity);

        IPage<DeviceEnergyPeriodRow> periodPage = deviceEnergyMapper.pagePeriods(
                new Page<>(query.getPageNum(), query.getPageSize()),
                granularity.name(), range.start(), range.end());
        List<LocalDateTime> periods = periodPage.getRecords().stream()
                .map(DeviceEnergyPeriodRow::getPeriod)
                .toList();
        Map<String, Map<Long, BigDecimal>> values = loadValues(granularity, periods);

        return new EnergyByDeviceMatrixVO(columns, periodPage.getCurrent(), periodPage.getSize(),
                periodPage.getTotal(), toRows(periods, values, columns, meters, granularity));
    }

    @Override
    public EnergyByDeviceMatrixVO listForExport(EnergyByDeviceFilter filter) {
        EnergyRanges.validate(filter.getStartDate(), filter.getEndDate(), filter.getGranularity());
        EnergyGranularity granularity = EnergyRanges.normalize(filter.getGranularity());
        List<DeviceOptionVO> meters = devDeviceMapper.selectEnergyDeviceOptions();
        List<EnergyDeviceColumnVO> columns = buildColumns(meters, filter.getDeviceId());
        TimeRange range = rangeOf(filter.getStartDate(), filter.getEndDate(), granularity);

        List<LocalDateTime> periods = deviceEnergyMapper.listPeriods(
                        granularity.name(), range.start(), range.end()).stream()
                .map(DeviceEnergyPeriodRow::getPeriod)
                .toList();
        Map<String, Map<Long, BigDecimal>> values = loadValues(granularity, periods);
        List<EnergyByDeviceRowVO> rows = toRows(periods, values, columns, meters, granularity);
        return new EnergyByDeviceMatrixVO(columns, 1, Math.max(rows.size(), 1), rows.size(), rows);
    }

    /**
     * 生成宽表列：全部电表按设备顺序排列，末列固定为系统总表。
     * 传入设备 ID 时只保留该设备列；设备不存在或未配置电量测点时报参数错误。
     */
    private List<EnergyDeviceColumnVO> buildColumns(List<DeviceOptionVO> meters, Long deviceId) {
        if (deviceId != null && deviceId < 0) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "设备 ID 不合法");
        }
        List<DeviceOptionVO> selected = meters;
        if (deviceId != null && deviceId > 0) {
            selected = meters.stream()
                    .filter(meter -> deviceId.equals(meter.getId()))
                    .toList();
            if (selected.isEmpty()) {
                throw new BusinessException(ErrorCode.PARAM_INVALID, "设备不存在或未配置电量测点");
            }
        }

        List<EnergyDeviceColumnVO> columns = new ArrayList<>(selected.size() + 1);
        for (DeviceOptionVO meter : selected) {
            columns.add(new EnergyDeviceColumnVO(meter.getId(), meter.getName()));
        }
        columns.add(new EnergyDeviceColumnVO(
                EnergyConstants.SYSTEM_TOTAL_DEVICE_ID, EnergyConstants.SYSTEM_TOTAL_DEVICE_NAME));
        return columns;
    }

    /**
     * 计算查询时间范围：时/日粒度按自然日，月粒度按自然月。
     */
    private TimeRange rangeOf(LocalDate start, LocalDate end, EnergyGranularity granularity) {
        if (granularity == EnergyGranularity.MONTH) {
            return new TimeRange(
                    YearMonth.from(start).atDay(1).atStartOfDay(),
                    YearMonth.from(end).plusMonths(1).atDay(1).atStartOfDay());
        }
        return new TimeRange(start.atStartOfDay(), end.plusDays(1).atStartOfDay());
    }

    /**
     * 取当前页时间桶对应的全部设备取值；时间桶降序且连续，用首尾外扩一个桶即可覆盖。
     */
    private Map<String, Map<Long, BigDecimal>> loadValues(EnergyGranularity granularity,
                                                          List<LocalDateTime> periods) {
        Map<String, Map<Long, BigDecimal>> values = new HashMap<>();
        if (periods.isEmpty()) {
            return values;
        }

        LocalDateTime newest = periods.get(0);
        LocalDateTime oldest = periods.get(periods.size() - 1);
        TimeRange range = switch (granularity) {
            case HOUR -> new TimeRange(oldest, newest.plusHours(1));
            case DAY -> new TimeRange(oldest, newest.plusDays(1));
            case MONTH -> new TimeRange(oldest, newest.plusMonths(1));
        };
        for (DeviceEnergyValueRow row : deviceEnergyMapper.listValues(
                granularity.name(), range.start(), range.end())) {
            values.computeIfAbsent(formatPeriod(row.getStatTime(), granularity), key -> new HashMap<>())
                    .put(row.getDeviceId(), EnergyMath.nvl(row.getEnergy()));
        }
        return values;
    }

    /**
     * 按列顺序组装行；末列系统总表对全部电表设备求和，与列是否被筛选无关。
     */
    private List<EnergyByDeviceRowVO> toRows(List<LocalDateTime> periods,
                                             Map<String, Map<Long, BigDecimal>> values,
                                             List<EnergyDeviceColumnVO> columns,
                                             List<DeviceOptionVO> meters,
                                             EnergyGranularity granularity) {
        List<EnergyByDeviceRowVO> rows = new ArrayList<>(periods.size());
        for (LocalDateTime period : periods) {
            String time = formatPeriod(period, granularity);
            Map<Long, BigDecimal> byDevice = values.getOrDefault(time, Map.of());
            BigDecimal systemTotal = sumMeters(byDevice, meters);

            List<BigDecimal> rowValues = new ArrayList<>(columns.size());
            for (EnergyDeviceColumnVO column : columns) {
                rowValues.add(column.getDeviceId() == EnergyConstants.SYSTEM_TOTAL_DEVICE_ID
                        ? systemTotal
                        : EnergyMath.nvl(byDevice.get(column.getDeviceId())));
            }
            rows.add(new EnergyByDeviceRowVO(time, rowValues));
        }
        return rows;
    }

    private BigDecimal sumMeters(Map<Long, BigDecimal> byDevice, List<DeviceOptionVO> meters) {
        BigDecimal total = BigDecimal.ZERO;
        for (DeviceOptionVO meter : meters) {
            total = total.add(EnergyMath.nvl(byDevice.get(meter.getId())));
        }
        return total;
    }

    private String formatPeriod(LocalDateTime time, EnergyGranularity granularity) {
        return switch (granularity) {
            case HOUR -> time.format(HOUR_FORMAT);
            case DAY -> time.toLocalDate().toString();
            case MONTH -> time.format(MONTH_FORMAT);
        };
    }

    /**
     * 查询时间范围，左闭右开。
     */
    private record TimeRange(LocalDateTime start, LocalDateTime end) {
    }
}
