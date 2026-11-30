package com.lvbosen.thermal.module.dispatch.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.module.dispatch.dto.DispatchRunRow;
import com.lvbosen.thermal.module.dispatch.entity.BizForecastReview;
import com.lvbosen.thermal.module.dispatch.entity.BizLoadForecast;
import com.lvbosen.thermal.module.dispatch.enums.ForecastReviewConclusion;
import com.lvbosen.thermal.module.dispatch.mapper.BizForecastReviewMapper;
import com.lvbosen.thermal.module.dispatch.mapper.BizLoadForecastMapper;
import com.lvbosen.thermal.module.dispatch.mapper.DispatchMapper;
import com.lvbosen.thermal.module.dispatch.service.ForecastReviewService;
import com.lvbosen.thermal.module.dispatch.support.DispatchConstants;
import com.lvbosen.thermal.module.dispatch.support.DispatchLoadMath;
import com.lvbosen.thermal.module.dispatch.support.DispatchParamReader;
import com.lvbosen.thermal.module.dispatch.vo.ForecastReviewVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/**
 * T+1 回看实现：预测 96 点热量 vs 实际小时行热量。
 *
 * <p>预测热量 = Σ（15 分钟时点 MW × 0.25 h × 3.6 GJ/MWh）；实际热量 =
 * Σ（热泵供热量 +（G 区 + H 区蒸汽流量）× 蒸汽焓值），与运行数据页同源。
 * 偏差率为有符号值 {@code (实际 − 预测) ÷ 预测}，绝对偏差不超过阈值为可信，
 * 不超过 2 倍阈值为存疑，其余为不可信；阈值取 {@code forecast.deviation.threshold}，
 * 配置为 0 时任何非零偏差都判为不可信，负数回退默认值；阈值写入记录时留档，
 * 避免后续调参导致历史结论无法解释。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ForecastReviewServiceImpl implements ForecastReviewService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private static final int RATE_SCALE = 4;

    private static final int DISPLAY_SCALE = 2;

    private final BizForecastReviewMapper reviewMapper;

    private final BizLoadForecastMapper forecastMapper;

    private final DispatchMapper dispatchMapper;

    private final DispatchParamReader dispatchParamReader;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ForecastReviewVO get(LocalDate date) {
        LocalDate targetDate = date == null
                ? LocalDate.now(DispatchConstants.ZONE).minusDays(1) : date;
        BizForecastReview review = selectByDate(targetDate);
        if (review == null) {
            BizForecastReview computed = compute(targetDate);
            if (computed != null) {
                review = insertOrReload(computed);
            }
        }
        return toVO(targetDate, review);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int generate(LocalDate date) {
        if (date == null) {
            return 0;
        }
        BizForecastReview computed = compute(date);
        if (computed == null) {
            return 0;
        }
        BizForecastReview existing = selectByDate(date);
        if (existing == null) {
            reviewMapper.insert(computed);
            return 1;
        }
        // 回看允许刷新：次日 00:10 任务以最终运行数据覆盖白天补算的结果
        existing.setPredictedHeatGj(computed.getPredictedHeatGj());
        existing.setActualHeatGj(computed.getActualHeatGj());
        existing.setDeviationRate(computed.getDeviationRate());
        existing.setConclusion(computed.getConclusion());
        existing.setThreshold(computed.getThreshold());
        existing.setRemark(computed.getRemark());
        reviewMapper.updateById(existing);
        return 1;
    }

    /**
     * 按同一口径计算回看；预测不足 96 点、实测不足 24 小时行或预测热量非正时返回 {@code null}。
     */
    private BizForecastReview compute(LocalDate date) {
        List<BizLoadForecast> forecast = forecastMapper.selectByDateAndSource(
                date, DispatchConstants.SOURCE_MODEL);
        List<DispatchRunRow> actualRows = dispatchMapper.selectHourlyRun(
                date.atStartOfDay(), date.plusDays(1).atStartOfDay());
        if (forecast.size() < DispatchConstants.SLOTS_PER_DAY
                || actualRows.size() < DispatchConstants.HOURS_PER_DAY) {
            log.warn("T+1 回看跳过：{} 数据不完整，预测 {} 点，实际 {} 小时行",
                    date, forecast.size(), actualRows.size());
            return null;
        }

        BigDecimal enthalpy = dispatchParamReader.load(DispatchConstants.PARAM_STEAM_ENTHALPY);
        BigDecimal predictedHeat = BigDecimal.ZERO;
        for (BizLoadForecast point : forecast) {
            predictedHeat = predictedHeat.add(DispatchLoadMath.slotHeatGj(point.getLoadMw()));
        }
        BigDecimal actualHeat = BigDecimal.ZERO;
        for (DispatchRunRow row : actualRows) {
            actualHeat = actualHeat.add(DispatchLoadMath.hourlyHeatGj(row, enthalpy));
        }
        predictedHeat = predictedHeat.setScale(DISPLAY_SCALE, RoundingMode.HALF_UP);
        actualHeat = actualHeat.setScale(DISPLAY_SCALE, RoundingMode.HALF_UP);
        if (predictedHeat.signum() <= 0) {
            log.warn("T+1 回看跳过：{} 预测热量为 0", date);
            return null;
        }

        BigDecimal deviationRate = actualHeat.subtract(predictedHeat)
                .divide(predictedHeat, RATE_SCALE, RoundingMode.HALF_UP);
        BigDecimal threshold = dispatchParamReader.load(DispatchConstants.PARAM_REVIEW_THRESHOLD);
        if (threshold.signum() < 0) {
            threshold = DispatchConstants.DEFAULT_REVIEW_THRESHOLD;
        }
        ForecastReviewConclusion conclusion = conclude(deviationRate, threshold);

        BizForecastReview review = new BizForecastReview();
        review.setReviewDate(date);
        review.setPredictedHeatGj(predictedHeat);
        review.setActualHeatGj(actualHeat);
        review.setDeviationRate(deviationRate);
        review.setConclusion(conclusion.name());
        review.setThreshold(threshold.setScale(RATE_SCALE, RoundingMode.HALF_UP));
        review.setRemark("预测 96 点 vs stat_run_data 小时行");
        return review;
    }

    private ForecastReviewConclusion conclude(BigDecimal deviationRate, BigDecimal threshold) {
        BigDecimal absolute = deviationRate.abs();
        if (absolute.compareTo(threshold) <= 0) {
            return ForecastReviewConclusion.TRUSTED;
        }
        BigDecimal doubtfulLimit = threshold.multiply(
                BigDecimal.valueOf(DispatchConstants.REVIEW_DOUBTFUL_FACTOR));
        return absolute.compareTo(doubtfulLimit) <= 0
                ? ForecastReviewConclusion.DOUBTFUL
                : ForecastReviewConclusion.UNTRUSTED;
    }

    private BizForecastReview insertOrReload(BizForecastReview computed) {
        try {
            reviewMapper.insert(computed);
            return computed;
        } catch (DuplicateKeyException ex) {
            log.info("T+1 回看已由其他请求生成，读取已有记录：date={}", computed.getReviewDate());
            return selectByDate(computed.getReviewDate());
        }
    }

    private BizForecastReview selectByDate(LocalDate date) {
        return reviewMapper.selectOne(Wrappers.<BizForecastReview>lambdaQuery()
                .eq(BizForecastReview::getReviewDate, date)
                .orderByDesc(BizForecastReview::getId)
                .last("LIMIT 1"));
    }

    private ForecastReviewVO toVO(LocalDate date, BizForecastReview review) {
        ForecastReviewVO vo = new ForecastReviewVO();
        vo.setReviewDate(date);
        if (review == null) {
            vo.setHasData(false);
            return vo;
        }
        vo.setHasData(true);
        vo.setPredictedHeatGj(review.getPredictedHeatGj());
        vo.setActualHeatGj(review.getActualHeatGj());
        vo.setDeviationRate(review.getDeviationRate());
        vo.setDeviationPercent(percent(review.getDeviationRate()));
        vo.setConclusion(review.getConclusion());
        vo.setConclusionLabel(ForecastReviewConclusion.of(review.getConclusion()).getLabel());
        vo.setThreshold(review.getThreshold());
        vo.setThresholdPercent(percent(review.getThreshold()));
        vo.setGeneratedAt(review.getUpdateTime() == null
                ? review.getCreateTime() : review.getUpdateTime());
        vo.setRemark(review.getRemark());
        return vo;
    }

    private BigDecimal percent(BigDecimal rate) {
        return rate == null ? null : rate.multiply(HUNDRED).setScale(DISPLAY_SCALE, RoundingMode.HALF_UP);
    }
}
