package com.lvbosen.thermal.module.carbon.job;

import com.lvbosen.thermal.module.carbon.service.CarbonAggregateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 能效碳排月度聚合任务。
 *
 * <p>每日 02:20 重算当年 1 至 12 月，覆盖“当月还在累计”的部分；应用启动后再补跑一次当年，
 * 避免演示环境在非整点启动时聚合表为空。已存在月份按月份更新，不删除后重建，
 * 重复执行不产生重复行。历史年份不自动回填，需要时按年度重跑；任务异常只记录日志，
 * 不中断后续调度。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CarbonMonthlyAggregateJob {

    private final CarbonAggregateService aggregateService;

    @Scheduled(cron = "0 20 2 * * *")
    public void aggregateDaily() {
        runSafely(LocalDate.now().getYear(), "每日重算年度碳排");
    }

    @EventListener(ApplicationReadyEvent.class)
    public void aggregateOnStartup() {
        runSafely(LocalDate.now().getYear(), "启动补齐年度碳排");
    }

    private void runSafely(int year, String scene) {
        try {
            int months = aggregateService.aggregateYear(year);
            log.info("{}完成：year={}, months={}", scene, year, months);
        } catch (Exception ex) {
            log.error("{}失败：year={}", scene, year, ex);
        }
    }
}
