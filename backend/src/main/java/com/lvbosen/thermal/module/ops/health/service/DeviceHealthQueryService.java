package com.lvbosen.thermal.module.ops.health.service;

import com.lvbosen.thermal.module.ops.health.dto.HealthQuery;
import com.lvbosen.thermal.module.ops.health.vo.HealthDetailVO;
import com.lvbosen.thermal.module.ops.health.vo.HealthDeviceVO;
import com.lvbosen.thermal.module.ops.health.vo.HealthSummaryVO;

import java.util.List;

/**
 * 设备健康查询服务。
 */
public interface DeviceHealthQueryService {

    /**
     * 四项统计：平均健康分、低分设备数、待维护设备数与台账总数，随类型筛选收窄。
     */
    HealthSummaryVO summary(HealthQuery query);

    /**
     * 每台设备最新一次评估，按健康分升序返回。
     */
    List<HealthDeviceVO> list(HealthQuery query);

    /**
     * 设备健康详情：评分构成、生效规则与最近 12 次趋势。
     */
    HealthDetailVO detail(Long deviceId);
}
