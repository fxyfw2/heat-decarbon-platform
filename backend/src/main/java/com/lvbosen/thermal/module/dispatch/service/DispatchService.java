package com.lvbosen.thermal.module.dispatch.service;

import com.lvbosen.thermal.module.dispatch.vo.DispatchIndicatorVO;
import com.lvbosen.thermal.module.dispatch.vo.LoadForecastVO;

import java.time.LocalDate;

/**
 * 优化调度查询服务：四项指标与 24 小时负荷/电价曲线。
 */
public interface DispatchService {

    /**
     * 查询当天的四项指标；当前电价档位依赖打开页面的时刻，因此不接受日期参数。
     */
    DispatchIndicatorVO getIndicators();

    /**
     * 查询指定日期的预测、实测与电价曲线；日期为空时取业务时区的当天。
     */
    LoadForecastVO getLoadForecast(LocalDate date);
}
