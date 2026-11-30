package com.lvbosen.thermal.module.dispatch.job;

import com.lvbosen.thermal.module.dispatch.service.LoadForecastService;
import com.lvbosen.thermal.module.dispatch.support.DispatchConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 负荷预测定时任务。
 *
 * <p>每日 06:00 生成次日 96 点预测并整份替换库内记录；任务异常只记录日志，不中断后续调度。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LoadForecastJob {

    private final LoadForecastService loadForecastService;

    @Scheduled(cron = "0 0 6 * * *", zone = "Asia/Shanghai")
    public void generateTomorrowForecast() {
        LocalDate tomorrow = LocalDate.now(DispatchConstants.ZONE).plusDays(1);
        try {
            int points = loadForecastService.generate(tomorrow);
            log.info("次日负荷预测任务完成：date={}, points={}", tomorrow, points);
        } catch (Exception ex) {
            log.error("次日负荷预测任务失败：date={}", tomorrow, ex);
        }
    }
}
