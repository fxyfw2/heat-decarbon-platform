package com.lvbosen.thermal.module.dispatch.service;

import java.time.LocalDate;

/**
 * 负荷预测服务。
 */
public interface LoadForecastService {

    /**
     * 生成指定日期的 96 点负荷预测并整份替换库内 {@code MODEL} 记录。
     *
     * <p>重复执行结果一致，不会产生重复行；历史运行数据为空时跳过并返回 0。</p>
     */
    int generate(LocalDate forecastDate);
}
