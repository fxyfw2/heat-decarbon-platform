package com.lvbosen.thermal.module.ops.workorder.support;

import lombok.Data;

/**
 * 设备与未闭环工单号的联合行，供设备健康页标记“已派单”。
 */
@Data
public class DeviceWorkOrderRow {

    private Long deviceId;

    private String orderNo;
}
