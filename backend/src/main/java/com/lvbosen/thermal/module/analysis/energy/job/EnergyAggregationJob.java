package com.lvbosen.thermal.module.analysis.energy.job;

import com.lvbosen.thermal.module.analysis.energy.service.EnergyAggregationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * 分时能耗聚合定时任务。
 *
 * <p>每 5 分钟刷新当日与当月聚合，支撑当日数据的准实时查看；每日 00:10 对昨日做最终重算；
 * 每月 1 日 00:20 重算上月。任务异常只记录日志，不中断后续调度。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EnergyAggregationJob {

    private final EnergyAggregationService energyAggregationService;

    /**
     * 每 5 分钟重算当日，并同步刷新当月月聚合，保证当月数据在月内即可查看。
     */
    @Scheduled(cron = "0 */5 * * * *")
    public void aggregateCurrentDay() {
        LocalDate today = LocalDate.now();
        try {
            energyAggregationService.aggregateDay(today);
            energyAggregationService.aggregateMonth(YearMonth.from(today));
        } catch (Exception ex) {
            log.error("分时能耗当日聚合或当月刷新失败：date={}", today, ex);
        }
    }

    /**
     * 每日 00:10 重算昨日，补齐 23:55 之后的数据。
     */
    @Scheduled(cron = "0 10 0 * * *")
    public void aggregateYesterday() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        try {
            energyAggregationService.aggregateDay(yesterday);
            log.info("分时能耗昨日聚合完成：date={}", yesterday);
        } catch (Exception ex) {
            log.error("分时能耗昨日聚合失败：date={}", yesterday, ex);
        }
    }

    /**
     * 每月 1 日 00:20 重算上月；此时上月最后一天的日聚合已在 00:10 完成。
     */
    @Scheduled(cron = "0 20 0 1 * *")
    public void aggregateLastMonth() {
        YearMonth lastMonth = YearMonth.now().minusMonths(1);
        try {
            energyAggregationService.aggregateMonth(lastMonth);
            log.info("分时能耗月聚合完成：month={}", lastMonth);
        } catch (Exception ex) {
            log.error("分时能耗月聚合失败：month={}", lastMonth, ex);
        }
    }
}
