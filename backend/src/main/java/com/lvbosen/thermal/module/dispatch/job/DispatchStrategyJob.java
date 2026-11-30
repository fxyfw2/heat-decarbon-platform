package com.lvbosen.thermal.module.dispatch.job;

import com.lvbosen.thermal.module.dispatch.service.DispatchStrategyService;
import com.lvbosen.thermal.module.dispatch.support.DispatchConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 调度策略生成任务。
 *
 * <p>负荷预测 06:00 生成次日曲线，本任务 06:10 基于该曲线、生效电价、蓄热容量与
 * 电锅炉允许时段生成次日策略；已有策略或数据不完整时跳过，重复执行不产生重复行。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DispatchStrategyJob {

    private final DispatchStrategyService dispatchStrategyService;

    @Scheduled(cron = "0 10 6 * * *", zone = "Asia/Shanghai")
    public void generateTomorrowStrategies() {
        LocalDate tomorrow = LocalDate.now(DispatchConstants.ZONE).plusDays(1);
        try {
            int generated = dispatchStrategyService.generate(tomorrow);
            log.info("次日调度策略任务完成：date={}, strategies={}", tomorrow, generated);
        } catch (Exception ex) {
            log.error("次日调度策略任务失败：date={}", tomorrow, ex);
        }
    }
}
