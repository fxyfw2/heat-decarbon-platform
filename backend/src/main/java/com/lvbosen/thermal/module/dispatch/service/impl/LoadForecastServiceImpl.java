package com.lvbosen.thermal.module.dispatch.service.impl;

import com.lvbosen.thermal.module.dispatch.dto.DispatchRunRow;
import com.lvbosen.thermal.module.dispatch.entity.BizLoadForecast;
import com.lvbosen.thermal.module.dispatch.mapper.BizLoadForecastMapper;
import com.lvbosen.thermal.module.dispatch.mapper.DispatchMapper;
import com.lvbosen.thermal.module.dispatch.service.LoadForecastService;
import com.lvbosen.thermal.module.dispatch.support.DispatchConstants;
import com.lvbosen.thermal.module.dispatch.support.DispatchLoadMath;
import com.lvbosen.thermal.module.dispatch.support.DispatchMath;
import com.lvbosen.thermal.module.dispatch.support.DispatchParamReader;
import com.lvbosen.thermal.module.dispatch.support.DispatchSlots;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 负荷预测实现：最近 28 天同星期均值 + 季节修正 + 生产日历修正。
 *
 * <p>历史负荷取 {@code stat_run_data} 小时行，口径为“热泵供热量 + G/H 区蒸汽流量 × 蒸汽焓值”；
 * 每个小时样本平铺到该小时的 4 个 15 分钟时段，因此 96 点曲线保持小时级变化。
 * 同星期某小时没有样本时，先回退该星期的整体均值，再回退全窗口均值，避免曲线出现断点。
 * 当前未接入气象与生产日历系统，温度修正按月份、生产日历修正按星期取值，参数集中在
 * {@link #temperatureFactor(Month)} 与 {@link #productionFactor(DayOfWeek)}，接入外部数据后替换即可。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoadForecastServiceImpl implements LoadForecastService {

    private static final int CALC_SCALE = 10;

    private final BizLoadForecastMapper forecastMapper;

    private final DispatchMapper dispatchMapper;

    private final DispatchParamReader dispatchParamReader;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int generate(LocalDate forecastDate) {
        if (forecastDate == null) {
            return 0;
        }
        LocalDate historyStart = forecastDate.minusDays(DispatchConstants.HISTORY_DAYS);
        List<DispatchRunRow> history = dispatchMapper.selectHourlyRun(
                historyStart.atStartOfDay(), forecastDate.atStartOfDay());
        if (history.isEmpty()) {
            log.warn("负荷预测跳过：{} 至 {} 没有运行数据", historyStart, forecastDate.minusDays(1));
            return 0;
        }

        BigDecimal steamEnthalpy = dispatchParamReader.load(DispatchConstants.PARAM_STEAM_ENTHALPY);
        Map<Integer, Map<Integer, List<BigDecimal>>> samples = new HashMap<>();
        BigDecimal totalLoad = BigDecimal.ZERO;
        for (DispatchRunRow row : history) {
            BigDecimal loadMw = DispatchLoadMath.hourlyLoadMw(row, steamEnthalpy);
            samples.computeIfAbsent(row.getStatDate().getDayOfWeek().getValue(), key -> new HashMap<>())
                    .computeIfAbsent(row.getStatHour(), key -> new ArrayList<>())
                    .add(loadMw);
            totalLoad = totalLoad.add(loadMw);
        }
        BigDecimal overallAverage = totalLoad.divide(
                BigDecimal.valueOf(history.size()), CALC_SCALE, RoundingMode.HALF_UP);
        Map<Integer, BigDecimal> weekdayAverages = averageByWeekday(samples);

        int weekday = forecastDate.getDayOfWeek().getValue();
        Map<Integer, List<BigDecimal>> hourlySamples = samples.get(weekday);
        BigDecimal weekdayAverage = weekdayAverages.get(weekday);
        BigDecimal[] hourlyAverages = new BigDecimal[24];
        for (int hour = 0; hour < hourlyAverages.length; hour++) {
            hourlyAverages[hour] = averageForHour(hourlySamples, weekdayAverage, overallAverage, hour);
        }

        BigDecimal temperatureFactor = temperatureFactor(forecastDate.getMonth());
        BigDecimal calendarFactor = productionFactor(forecastDate.getDayOfWeek());
        LocalDateTime baseTime = forecastDate.atStartOfDay();
        List<BizLoadForecast> points = new ArrayList<>(DispatchConstants.SLOTS_PER_DAY);
        for (int slot = 0; slot < DispatchConstants.SLOTS_PER_DAY; slot++) {
            BigDecimal loadMw = hourlyAverages[slot / DispatchSlots.SLOTS_PER_HOUR]
                    .multiply(temperatureFactor)
                    .multiply(calendarFactor);
            BizLoadForecast point = new BizLoadForecast();
            point.setForecastDate(forecastDate);
            point.setForecastTime(baseTime.plusMinutes((long) slot * DispatchConstants.SLOT_MINUTES));
            point.setLoadMw(DispatchMath.display(loadMw, 3));
            point.setSource(DispatchConstants.SOURCE_MODEL);
            point.setModelVersion(DispatchConstants.MODEL_VERSION);
            points.add(point);
        }

        int replaced = forecastMapper.physicalDeleteByDateAndSource(
                forecastDate, DispatchConstants.SOURCE_MODEL);
        for (BizLoadForecast point : points) {
            forecastMapper.insert(point);
        }
        log.info("负荷预测生成完成：date={}, points={}, replaced={}", forecastDate, points.size(), replaced);
        return points.size();
    }

    /**
     * 按星期汇总整体均值，作为同星期某小时缺样本时的第一层回退。
     */
    private Map<Integer, BigDecimal> averageByWeekday(Map<Integer, Map<Integer, List<BigDecimal>>> samples) {
        Map<Integer, BigDecimal> averages = new HashMap<>();
        for (Map.Entry<Integer, Map<Integer, List<BigDecimal>>> entry : samples.entrySet()) {
            BigDecimal sum = BigDecimal.ZERO;
            int count = 0;
            for (List<BigDecimal> values : entry.getValue().values()) {
                for (BigDecimal value : values) {
                    sum = sum.add(value);
                    count++;
                }
            }
            if (count > 0) {
                averages.put(entry.getKey(), sum.divide(BigDecimal.valueOf(count), CALC_SCALE, RoundingMode.HALF_UP));
            }
        }
        return averages;
    }

    private BigDecimal averageForHour(Map<Integer, List<BigDecimal>> hourlySamples, BigDecimal weekdayAverage,
                                      BigDecimal overallAverage, int hour) {
        List<BigDecimal> values = hourlySamples == null ? null : hourlySamples.get(hour);
        if (values != null && !values.isEmpty()) {
            BigDecimal sum = BigDecimal.ZERO;
            for (BigDecimal value : values) {
                sum = sum.add(value);
            }
            return sum.divide(BigDecimal.valueOf(values.size()), CALC_SCALE, RoundingMode.HALF_UP);
        }
        return weekdayAverage != null ? weekdayAverage : overallAverage;
    }

    /**
     * 温度修正：采暖季上调、夏季下调，过渡季保持基准。
     */
    private BigDecimal temperatureFactor(Month month) {
        return switch (month) {
            case NOVEMBER, DECEMBER, JANUARY, FEBRUARY, MARCH -> new BigDecimal("1.05");
            case APRIL, OCTOBER -> BigDecimal.ONE;
            case MAY, SEPTEMBER -> new BigDecimal("0.95");
            default -> new BigDecimal("0.90");
        };
    }

    /**
     * 生产日历修正：工作日满负荷，周六、周日分别按 0.95、0.90 折减；法定节假日尚未接入。
     */
    private BigDecimal productionFactor(DayOfWeek dayOfWeek) {
        return switch (dayOfWeek) {
            case SATURDAY -> new BigDecimal("0.95");
            case SUNDAY -> new BigDecimal("0.90");
            default -> BigDecimal.ONE;
        };
    }
}
