package com.lvbosen.thermal.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 定时任务开关：实时推送、聚合统计与报表生成均依赖该能力。
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
