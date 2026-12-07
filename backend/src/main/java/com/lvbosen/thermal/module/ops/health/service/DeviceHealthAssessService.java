package com.lvbosen.thermal.module.ops.health.service;

import java.time.LocalDate;

/**
 * 设备健康评估服务。
 */
public interface DeviceHealthAssessService {

    /**
     * 对全部纳入健康页的设备生成指定日期的评估结果；同设备同日期重复执行时覆盖更新，
     * 返回处理的设备数。
     */
    int assess(LocalDate assessDate);
}
