package com.lvbosen.thermal.module.ops.workorder.service;

import com.lvbosen.thermal.module.ops.workorder.dto.WorkOrderCreateRequest;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderVO;

/**
 * 维保工单写服务。
 */
public interface WorkOrderCommandService {

    /**
     * 手动建单：来源固定为 MANUAL，初始状态为待接单。
     */
    WorkOrderVO create(WorkOrderCreateRequest request);
}
