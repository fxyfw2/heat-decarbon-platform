package com.lvbosen.thermal.module.analysis.energy.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.api.PageResult;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.module.analysis.energy.EnergyGranularity;
import com.lvbosen.thermal.module.analysis.energy.dto.EnergyBucketRow;
import com.lvbosen.thermal.module.analysis.energy.dto.TimeSharingEnergyFilter;
import com.lvbosen.thermal.module.analysis.energy.dto.TimeSharingEnergyQuery;
import com.lvbosen.thermal.module.analysis.energy.mapper.TimeSharingEnergyMapper;
import com.lvbosen.thermal.module.analysis.energy.service.TimeSharingEnergyService;
import com.lvbosen.thermal.module.analysis.energy.support.EnergyConstants;
import com.lvbosen.thermal.module.analysis.energy.support.EnergyMath;
import com.lvbosen.thermal.module.analysis.energy.vo.TimeSharingEnergyVO;
import com.lvbosen.thermal.module.device.mapper.DevDeviceMapper;
import com.lvbosen.thermal.module.device.vo.DeviceOptionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 分时能耗查询服务实现。
 *
 * <p>时/日/月三种粒度分别读取测点历史值、分时能耗日聚合表、分时能耗月聚合表；
 * 总能耗由五个档位分项求和，保证列表口径恒等。查询区间按粒度设置上限，
 * 避免一次请求扫描过多时序数据。</p>
 */
@Service
@RequiredArgsConstructor
public class TimeSharingEnergyServiceImpl implements TimeSharingEnergyService {

    private static final int HOUR_MAX_DAYS = 31;
    private static final int DAY_MAX_DAYS = 366;
    private static final int MONTH_MAX_MONTHS = 60;

    private final TimeSharingEnergyMapper timeSharingEnergyMapper;
    private final DevDeviceMapper devDeviceMapper;

    @Override
    public List<DeviceOptionVO> listDeviceOptions() {
        return devDeviceMapper.selectEnergyDeviceOptions();
    }

    @Override
    public PageResult<TimeSharingEnergyVO> page(TimeSharingEnergyQuery query) {
        validate(query);
        long deviceId = normalizeDeviceId(query.getDeviceId());
        EnergyGranularity granularity = normalizeGranularity(query.getGranularity());
        LocalDate start = query.getStartDate();
        LocalDate end = query.getEndDate();

        IPage<EnergyBucketRow> page = switch (granularity) {
            case HOUR -> timeSharingEnergyMapper.pageHourly(
                    new Page<>(query.getPageNum(), query.getPageSize()), deviceId,
                    start.atStartOfDay(), end.plusDays(1).atStartOfDay());
            case MONTH -> timeSharingEnergyMapper.pageMonthly(
                    new Page<>(query.getPageNum(), query.getPageSize()), deviceId,
                    YearMonth.from(start).toString(), YearMonth.from(end).toString());
            case DAY -> timeSharingEnergyMapper.pageDaily(
                    new Page<>(query.getPageNum(), query.getPageSize()), deviceId, start, end);
        };

        List<TimeSharingEnergyVO> records = page.getRecords().stream().map(this::toVO).toList();
        return PageResult.of(query.getPageNum(), query.getPageSize(), page.getTotal(), records);
    }

    @Override
    public List<TimeSharingEnergyVO> listForExport(TimeSharingEnergyFilter filter) {
        validate(filter);
        long deviceId = normalizeDeviceId(filter.getDeviceId());
        EnergyGranularity granularity = normalizeGranularity(filter.getGranularity());
        LocalDate start = filter.getStartDate();
        LocalDate end = filter.getEndDate();

        List<EnergyBucketRow> rows = switch (granularity) {
            case HOUR -> timeSharingEnergyMapper.listHourly(
                    deviceId, start.atStartOfDay(), end.plusDays(1).atStartOfDay());
            case MONTH -> timeSharingEnergyMapper.listMonthly(
                    deviceId, YearMonth.from(start).toString(), YearMonth.from(end).toString());
            case DAY -> timeSharingEnergyMapper.listDaily(deviceId, start, end);
        };
        return rows.stream().map(this::toVO).toList();
    }

    /**
     * 校验日期区间与粒度；区间上限按最坏情况（逐小时）控制单次查询规模。
     */
    private void validate(TimeSharingEnergyFilter filter) {
        LocalDate start = filter.getStartDate();
        LocalDate end = filter.getEndDate();
        if (start == null || end == null) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "请选择查询日期区间");
        }
        if (start.isAfter(end)) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "开始日期不能晚于结束日期");
        }

        long days = ChronoUnit.DAYS.between(start, end) + 1;
        switch (normalizeGranularity(filter.getGranularity())) {
            case HOUR -> {
                if (days > HOUR_MAX_DAYS) {
                    throw new BusinessException(ErrorCode.PARAM_INVALID, "时粒度查询区间不能超过 31 天");
                }
            }
            case DAY -> {
                if (days > DAY_MAX_DAYS) {
                    throw new BusinessException(ErrorCode.PARAM_INVALID, "日粒度查询区间不能超过 366 天");
                }
            }
            case MONTH -> {
                long months = ChronoUnit.MONTHS.between(
                        start.withDayOfMonth(1), end.withDayOfMonth(1)) + 1;
                if (months > MONTH_MAX_MONTHS) {
                    throw new BusinessException(ErrorCode.PARAM_INVALID, "月粒度查询区间不能超过 60 个月");
                }
            }
        }
    }

    private long normalizeDeviceId(Long deviceId) {
        long value = deviceId == null ? EnergyConstants.SYSTEM_TOTAL_DEVICE_ID : deviceId;
        if (value < 0) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "设备 ID 不合法");
        }
        return value;
    }

    private EnergyGranularity normalizeGranularity(EnergyGranularity granularity) {
        return granularity == null ? EnergyGranularity.DAY : granularity;
    }

    private TimeSharingEnergyVO toVO(EnergyBucketRow row) {
        BigDecimal sharp = EnergyMath.nvl(row.getSharpEnergy());
        BigDecimal peak = EnergyMath.nvl(row.getPeakEnergy());
        BigDecimal flat = EnergyMath.nvl(row.getFlatEnergy());
        BigDecimal valley = EnergyMath.nvl(row.getValleyEnergy());
        BigDecimal deepValley = EnergyMath.nvl(row.getDeepValleyEnergy());

        TimeSharingEnergyVO vo = new TimeSharingEnergyVO();
        vo.setTime(row.getPeriod());
        vo.setTotalEnergy(EnergyMath.sum(sharp, peak, flat, valley, deepValley));
        vo.setSharpEnergy(sharp);
        vo.setPeakEnergy(peak);
        vo.setFlatEnergy(flat);
        vo.setValleyEnergy(valley);
        vo.setDeepValleyEnergy(deepValley);
        vo.setUnit(EnergyConstants.UNIT);
        return vo;
    }
}
