package com.lvbosen.thermal.module.subscription.job;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.module.subscription.entity.MsgSubscription;
import com.lvbosen.thermal.module.subscription.enums.SendTrigger;
import com.lvbosen.thermal.module.subscription.mapper.MsgSubscriptionMapper;
import com.lvbosen.thermal.module.subscription.service.SubscriptionSendService;
import com.lvbosen.thermal.module.subscription.support.SubscriptionSchedule;
import com.lvbosen.thermal.module.subscription.support.SubscriptionSettings;
import com.lvbosen.thermal.module.subscription.vo.SendResultVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 报表订阅定时发送任务。
 *
 * <p>每分钟扫描一次启用的订阅，按周期推导应发时点，只有落在补发宽限窗口内且尚未发送的
 * 订阅才触发生成与投递（判定见 {@link SubscriptionSchedule}）。停用的订阅不参与扫描，
 * 因此页面开关保存后立即生效。</p>
 *
 * <p>单实例下用进程内标记防止上一轮未结束时重入；单封投递最长约三次 SMTP 超时，
 * 可能跨越一分钟，重入保护避免同一时点被重复发送。单个订阅失败不影响其余订阅。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SubscriptionSendJob {

    private final MsgSubscriptionMapper subscriptionMapper;

    private final SubscriptionSendService subscriptionSendService;

    private final SubscriptionSettings subscriptionSettings;

    private final AtomicBoolean running = new AtomicBoolean(false);

    @Scheduled(cron = "0 * * * * *")
    public void scan() {
        if (!running.compareAndSet(false, true)) {
            log.warn("上一轮订阅扫描尚未结束，跳过本次扫描");
            return;
        }
        try {
            runScan(LocalDateTime.now());
        } finally {
            running.set(false);
        }
    }

    /**
     * 应用启动后立即扫描一次；补发窗口之外的时点不会触发，重启不会集中补发历史报表。
     */
    @EventListener(ApplicationReadyEvent.class)
    public void scanOnStartup() {
        scan();
    }

    private void runScan(LocalDateTime now) {
        List<MsgSubscription> subscriptions = subscriptionMapper.selectList(
                Wrappers.<MsgSubscription>lambdaQuery()
                        .eq(MsgSubscription::getEnabled, true)
                        .orderByAsc(MsgSubscription::getId));
        if (subscriptions.isEmpty()) {
            return;
        }
        int graceMinutes = subscriptionSettings.graceMinutes();
        for (MsgSubscription subscription : subscriptions) {
            if (!SubscriptionSchedule.isDue(subscription, now, graceMinutes)) {
                continue;
            }
            try {
                // 扫描开始时读取的是启用快照，发送前再确认一次，尽量缩小“刚停用仍发出”的窗口
                MsgSubscription latest = subscriptionMapper.selectById(subscription.getId());
                if (latest == null || !Boolean.TRUE.equals(latest.getEnabled())) {
                    log.info("订阅在扫描期间被停用或删除，跳过发送：id={}", subscription.getId());
                    continue;
                }
                SendResultVO result = subscriptionSendService.send(latest.getId(),
                        SendTrigger.SCHEDULED);
                log.info("订阅定时发送完成：id={}, name={}, success={}, retryCount={}",
                        latest.getId(), latest.getSubscriptionName(),
                        result.isSuccess(), result.getRetryCount());
            } catch (Exception ex) {
                log.error("订阅定时发送异常：id={}, name={}", subscription.getId(),
                        subscription.getSubscriptionName(), ex);
            }
        }
    }
}
