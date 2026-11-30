package com.lvbosen.thermal.module.dispatch.job;

import com.lvbosen.thermal.module.dispatch.service.ForecastReviewService;
import com.lvbosen.thermal.module.dispatch.support.DispatchConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * T+1 回看任务。
 *
 * <p>每日 00:10 回看昨日：把前一日 96 点预测热量与运行数据小时行汇总的实际热量对比，
 * 计算偏差率与模型结论并落库；预测不足 96 点或实测不足 24 小时行时跳过，页面仍可展示空态。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ForecastReviewJob {

    private final ForecastReviewService forecastReviewService;

    @Scheduled(cron = "0 10 0 * * *", zone = "Asia/Shanghai")
    public void reviewYesterday() {
        LocalDate yesterday = LocalDate.now(DispatchConstants.ZONE).minusDays(1);
        try {
            int generated = forecastReviewService.generate(yesterday);
            log.info("T+1 回看任务完成：date={}, generated={}", yesterday, generated);
        } catch (Exception ex) {
            log.error("T+1 回看任务失败：date={}", yesterday, ex);
        }
    }
}
