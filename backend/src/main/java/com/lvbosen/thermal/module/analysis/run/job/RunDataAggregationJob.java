package com.lvbosen.thermal.module.analysis.run.job;

import com.lvbosen.thermal.module.analysis.run.service.RunDataAggregationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * 运行数据聚合定时任务。
 *
 * <p>与分时能耗任务错开执行分钟：每 5 分钟刷新当日与当月，每日 00:15 重算昨日，
 * 每月 1 日 00:25 重算上月。任务异常只记录日志，不中断后续调度。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RunDataAggregationJob {

    private final RunDataAggregationService runDataAggregationService;

    /**
     * 每 5 分钟重算当日，并同步刷新当月月聚合。
     */
    @Scheduled(cron = "30 */5 * * * *")
    public void aggregateCurrentDay() {
        LocalDate today = LocalDate.now();
        try {
            runDataAggregationService.aggregateDay(today);
            runDataAggregationService.aggregateMonth(YearMonth.from(today));
        } catch (Exception ex) {
            log.error("运行数据当日聚合或当月刷新失败：date={}", today, ex);
        }
    }

    /**
     * 每日 00:15 重算昨日，补齐 23:55 之后的数据。
     */
    @Scheduled(cron = "0 15 0 * * *")
    public void aggregateYesterday() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        try {
            runDataAggregationService.aggregateDay(yesterday);
            log.info("运行数据昨日聚合完成：date={}", yesterday);
        } catch (Exception ex) {
            log.error("运行数据昨日聚合失败：date={}", yesterday, ex);
        }
    }

    /**
     * 每月 1 日 00:25 重算上月；此时上月最后一天的日聚合已在 00:15 完成。
     */
    @Scheduled(cron = "0 25 0 1 * *")
    public void aggregateLastMonth() {
        YearMonth lastMonth = YearMonth.now().minusMonths(1);
        try {
            runDataAggregationService.aggregateMonth(lastMonth);
            log.info("运行数据月聚合完成：month={}", lastMonth);
        } catch (Exception ex) {
            log.error("运行数据月聚合失败：month={}", lastMonth, ex);
        }
    }
}
