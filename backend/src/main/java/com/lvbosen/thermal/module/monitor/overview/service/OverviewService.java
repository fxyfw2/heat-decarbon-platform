package com.lvbosen.thermal.module.monitor.overview.service;

import com.lvbosen.thermal.module.monitor.overview.OverviewPeriod;
import com.lvbosen.thermal.module.monitor.overview.vo.OverviewVO;

/**
 * 运行总览指标服务。
 */
public interface OverviewService {

    /**
     * 按日/月/年统计节能、减碳、收益与能效指标。
     */
    OverviewVO getOverview(OverviewPeriod period);
}
