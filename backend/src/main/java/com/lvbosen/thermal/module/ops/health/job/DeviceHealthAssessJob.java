package com.lvbosen.thermal.module.ops.health.job;

import com.lvbosen.thermal.module.ops.health.service.DeviceHealthAssessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 设备健康评估定时任务。
 *
 * <p>每日 01:30 评估当天，覆盖运行时长、启停次数与振动电流等特征；应用启动后再补跑一次当天，
 * 避免演示环境在非整点启动时页面没有当天结果。评估按 {@code (device_id, assess_date)} 幂等，
 * 重复执行不会产生重复行。任务异常只记录日志，不中断后续调度。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeviceHealthAssessJob {

    private final DeviceHealthAssessService assessService;

    @Scheduled(cron = "0 30 1 * * *")
    public void assessDaily() {
        runSafely(LocalDate.now(), "每日健康评估");
    }

    @EventListener(ApplicationReadyEvent.class)
    public void assessOnStartup() {
        runSafely(LocalDate.now(), "启动补齐健康评估");
    }

    private void runSafely(LocalDate date, String scene) {
        try {
            int count = assessService.assess(date);
            log.info("{}完成：date={}, devices={}", scene, date, count);
        } catch (Exception ex) {
            log.error("{}失败：date={}", scene, date, ex);
        }
    }
}
