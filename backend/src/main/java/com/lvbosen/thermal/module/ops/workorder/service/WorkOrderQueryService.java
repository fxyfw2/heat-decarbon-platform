package com.lvbosen.thermal.module.ops.workorder.service;

import com.lvbosen.thermal.module.device.vo.DeviceOptionVO;
import com.lvbosen.thermal.module.ops.workorder.dto.WorkOrderQuery;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderStatsVO;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderVO;

import java.util.List;

/**
 * 维保工单查询服务：看板、四项统计与设备下拉。
 */
public interface WorkOrderQueryService {

    /**
     * 按来源返回全部工单，前端按状态分列组成看板。
     */
    List<WorkOrderVO> listBoard(WorkOrderQuery query);

    /**
     * 统计月工单数、闭环率、平均处理时长与未闭环超时数。
     */
    WorkOrderStatsVO stats();

    /**
     * 建单可选的设备下拉。
     */
    List<DeviceOptionVO> listDevices();
}
