package com.lvbosen.thermal.module.ops.health.service;

import com.lvbosen.thermal.module.ops.health.dto.HealthWorkOrderRequest;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderVO;

/**
 * 低分设备转健康预警工单服务。
 */
public interface DeviceHealthConvertService {

    /**
     * 按设备最新评估生成来源为“健康预警”的工单，初始进入待接单；
     * 健康分未低于阈值或已有未闭环健康预警工单时拒绝。
     */
    WorkOrderVO convert(Long deviceId, HealthWorkOrderRequest request);
}
