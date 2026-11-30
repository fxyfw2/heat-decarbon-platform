package com.lvbosen.thermal.module.dispatch.service.impl;

import com.lvbosen.thermal.module.config.price.service.ElectricityPriceService;
import com.lvbosen.thermal.module.config.price.vo.ElectricityPriceVO;
import com.lvbosen.thermal.module.dispatch.dto.DispatchRunRow;
import com.lvbosen.thermal.module.dispatch.entity.BizLoadForecast;
import com.lvbosen.thermal.module.dispatch.mapper.BizLoadForecastMapper;
import com.lvbosen.thermal.module.dispatch.mapper.DispatchMapper;
import com.lvbosen.thermal.module.dispatch.service.DispatchService;
import com.lvbosen.thermal.module.dispatch.support.DispatchConstants;
import com.lvbosen.thermal.module.dispatch.support.DispatchLoadMath;
import com.lvbosen.thermal.module.dispatch.support.DispatchMath;
import com.lvbosen.thermal.module.dispatch.support.DispatchParamReader;
import com.lvbosen.thermal.module.dispatch.support.DispatchPrices;
import com.lvbosen.thermal.module.dispatch.support.DispatchSlots;
import com.lvbosen.thermal.module.dispatch.support.PriceTier;
import com.lvbosen.thermal.module.dispatch.support.SavingEstimator;
import com.lvbosen.thermal.module.dispatch.vo.DispatchIndicatorVO;
import com.lvbosen.thermal.module.dispatch.vo.LoadForecastVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 优化调度查询实现。
 *
 * <p>四项指标与曲线共用同一批数据源：预测取 {@code biz_load_forecast}（MODEL），
 * 实测取 {@code stat_run_data} 小时行，电价取生效日期不晚于当日的最近一版，
 * 蓄热水箱充热量取液位测点，节费参数取 {@code sys_param}。</p>
 *
 * <p>预计节省电费按“峰段放热替代谷段蓄热”的日循环口径估算，详见 {@link SavingEstimator}；
 * 该值不是调度策略预计收益之和。指标接口固定查询当天，避免把历史日期的预测与当前时刻的
 * 电价档位拼在一起。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DispatchServiceImpl implements DispatchService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final BizLoadForecastMapper forecastMapper;

    private final DispatchMapper dispatchMapper;

    private final ElectricityPriceService electricityPriceService;

    private final DispatchParamReader dispatchParamReader;

    @Override
    @Transactional(readOnly = true)
    public DispatchIndicatorVO getIndicators() {
        LocalDate targetDate = LocalDate.now(DispatchConstants.ZONE);
        List<BizLoadForecast> forecast = forecastMapper.selectByDateAndSource(
                targetDate, DispatchConstants.SOURCE_MODEL);
        ElectricityPriceVO price = electricityPriceService.findEffective(targetDate);
        BigDecimal chargePct = dispatchMapper.selectLatestPointValue(DispatchConstants.POINT_TANK_LEVEL);
        Map<String, BigDecimal> params = dispatchParamReader.loadAll();

        DispatchIndicatorVO vo = new DispatchIndicatorVO();
        vo.setForecastDate(targetDate);
        vo.setHasForecast(!forecast.isEmpty());
        applyStorage(vo, params.get(DispatchConstants.PARAM_STORAGE_CAPACITY), chargePct);
        applyPrice(vo, price);

        if (forecast.isEmpty()) {
            log.info("优化调度无预测数据：date={}", targetDate);
            return vo;
        }

        vo.setForecastGeneratedAt(latestCreateTime(forecast));
        BigDecimal predictedHeatMwh = BigDecimal.ZERO;
        for (BizLoadForecast point : forecast) {
            predictedHeatMwh = predictedHeatMwh.add(DispatchLoadMath.slotHeatMwh(point.getLoadMw()));
        }
        vo.setPredictedHeatMwh(DispatchMath.display(predictedHeatMwh, 1));

        if (price == null) {
            log.warn("优化调度缺少 {} 的生效电价，预计节省电费不计算", targetDate);
        } else {
            vo.setExpectedSavingYuan(SavingEstimator.estimate(forecast, price, params));
        }
        return vo;
    }

    @Override
    @Transactional(readOnly = true)
    public LoadForecastVO getLoadForecast(LocalDate date) {
        LocalDate targetDate = date == null ? LocalDate.now(DispatchConstants.ZONE) : date;
        List<BizLoadForecast> forecast = forecastMapper.selectByDateAndSource(
                targetDate, DispatchConstants.SOURCE_MODEL);
        List<DispatchRunRow> actualRows = dispatchMapper.selectHourlyRun(
                targetDate.atStartOfDay(), targetDate.plusDays(1).atStartOfDay());
        ElectricityPriceVO price = electricityPriceService.findEffective(targetDate);

        LoadForecastVO vo = new LoadForecastVO();
        vo.setDate(targetDate);
        vo.setHasForecast(!forecast.isEmpty());
        vo.setHasActual(!actualRows.isEmpty());
        vo.setModelVersion(forecast.isEmpty() ? null : forecast.get(0).getModelVersion());
        vo.setGeneratedAt(latestCreateTime(forecast));
        vo.setForecast(forecast.isEmpty() ? List.of() : toForecastPoints(forecast));
        vo.setActual(actualRows.isEmpty()
                ? List.of()
                : toActualPoints(actualRows, dispatchParamReader.load(DispatchConstants.PARAM_STEAM_ENTHALPY)));
        vo.setPrices(price == null ? List.of() : toPricePoints(price));
        return vo;
    }

    private void applyStorage(DispatchIndicatorVO vo, BigDecimal capacity, BigDecimal chargePct) {
        vo.setStorageCapacityGj(DispatchMath.display(capacity, 2));
        if (chargePct == null) {
            return;
        }
        BigDecimal clamped = clampChargePct(chargePct);
        vo.setStorageChargePct(DispatchMath.display(clamped, 1));
        vo.setStorageHeatGj(DispatchMath.display(
                DispatchMath.divide(capacity.multiply(clamped), HUNDRED), 2));
    }

    private void applyPrice(DispatchIndicatorVO vo, ElectricityPriceVO price) {
        PriceTier tier = PriceTier.of(LocalTime.now(DispatchConstants.ZONE));
        vo.setPriceTier(tier.name());
        vo.setPriceTierLabel(tier.getLabel());
        if (price == null) {
            return;
        }
        vo.setCurrentPrice(DispatchMath.display(DispatchPrices.of(tier, price), 4));
        vo.setPriceEffectiveDate(price.getEffectiveDate());
    }

    private List<LoadForecastVO.LoadPointVO> toForecastPoints(List<BizLoadForecast> forecast) {
        LoadForecastVO.LoadPointVO[] slots = new LoadForecastVO.LoadPointVO[DispatchConstants.SLOTS_PER_DAY];
        for (BizLoadForecast point : forecast) {
            int slot = DispatchSlots.indexOf(point.getForecastTime().toLocalTime());
            if (slot < 0) {
                continue;
            }
            LoadForecastVO.LoadPointVO vo = new LoadForecastVO.LoadPointVO();
            vo.setTime(DispatchSlots.labelOf(slot));
            vo.setLoadMw(DispatchMath.display(point.getLoadMw(), 3));
            slots[slot] = vo;
        }
        return fillSlots(slots);
    }

    private List<LoadForecastVO.LoadPointVO> toActualPoints(List<DispatchRunRow> rows, BigDecimal steamEnthalpy) {
        LoadForecastVO.LoadPointVO[] slots = new LoadForecastVO.LoadPointVO[DispatchConstants.SLOTS_PER_DAY];
        for (DispatchRunRow row : rows) {
            if (row.getStatHour() == null || row.getStatHour() < 0 || row.getStatHour() >= 24) {
                continue;
            }
            BigDecimal loadMw = DispatchLoadMath.hourlyLoadMw(row, steamEnthalpy);
            int slotBase = row.getStatHour() * DispatchSlots.SLOTS_PER_HOUR;
            for (int offset = 0; offset < DispatchSlots.SLOTS_PER_HOUR; offset++) {
                int slot = slotBase + offset;
                LoadForecastVO.LoadPointVO vo = new LoadForecastVO.LoadPointVO();
                vo.setTime(DispatchSlots.labelOf(slot));
                vo.setLoadMw(DispatchMath.display(loadMw, 3));
                slots[slot] = vo;
            }
        }
        return fillSlots(slots);
    }

    private List<LoadForecastVO.PricePointVO> toPricePoints(ElectricityPriceVO price) {
        List<LoadForecastVO.PricePointVO> points = new ArrayList<>(DispatchConstants.SLOTS_PER_DAY);
        for (int slot = 0; slot < DispatchConstants.SLOTS_PER_DAY; slot++) {
            PriceTier tier = PriceTier.of(DispatchSlots.timeOf(slot));
            LoadForecastVO.PricePointVO vo = new LoadForecastVO.PricePointVO();
            vo.setTime(DispatchSlots.labelOf(slot));
            vo.setPriceTier(tier.name());
            vo.setPriceTierLabel(tier.getLabel());
            vo.setPrice(DispatchMath.display(DispatchPrices.of(tier, price), 4));
            points.add(vo);
        }
        return points;
    }

    /**
     * 补齐 96 个时点，缺失时点保留 null 负荷，前端按断点绘制而不是用 0 拉平曲线。
     */
    private List<LoadForecastVO.LoadPointVO> fillSlots(LoadForecastVO.LoadPointVO[] slots) {
        List<LoadForecastVO.LoadPointVO> points = new ArrayList<>(slots.length);
        for (int slot = 0; slot < slots.length; slot++) {
            LoadForecastVO.LoadPointVO point = slots[slot];
            if (point == null) {
                point = new LoadForecastVO.LoadPointVO();
                point.setTime(DispatchSlots.labelOf(slot));
            }
            points.add(point);
        }
        return points;
    }

    private BigDecimal clampChargePct(BigDecimal chargePct) {
        return chargePct.max(BigDecimal.ZERO).min(HUNDRED);
    }

    private LocalDateTime latestCreateTime(List<BizLoadForecast> forecast) {
        LocalDateTime latest = null;
        for (BizLoadForecast point : forecast) {
            LocalDateTime createTime = point.getCreateTime();
            if (createTime != null && (latest == null || createTime.isAfter(latest))) {
                latest = createTime;
            }
        }
        return latest;
    }
}
