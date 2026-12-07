package com.lvbosen.thermal.module.ops.workorder.service;

import com.lvbosen.thermal.module.ops.workorder.dto.HealthWorkOrderCreateRequest;
import com.lvbosen.thermal.module.ops.workorder.dto.WorkOrderCreateRequest;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderDetailVO;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderVO;

/**
 * 维保工单写服务。
 */
public interface WorkOrderCommandService {

    /**
     * 手动建单：来源固定为 MANUAL，初始状态为待接单，并写入创建流转记录。
     */
    WorkOrderVO create(WorkOrderCreateRequest request);

    /**
     * 健康预警转单：来源固定为 HEALTH_WARNING，初始状态为待接单；
     * 同一设备存在未闭环健康预警工单时拒绝，避免重复派单。
     */
    WorkOrderVO createFromHealth(HealthWorkOrderCreateRequest request);

    /**
     * 接单：待接单 → 处理中。
     */
    WorkOrderDetailVO accept(Long id, String remark);

    /**
     * 开始处理：处理中 → 处理中，仅记录实际开工时间与说明。
     */
    WorkOrderDetailVO process(Long id, String remark);

    /**
     * 提交验收：处理中 → 待验收。
     */
    WorkOrderDetailVO submit(Long id, String remark);

    /**
     * 验收闭环：待验收 → 已闭环，回填处理耗时。
     */
    WorkOrderDetailVO close(Long id, String remark);

    /**
     * 验收退回：待验收 → 处理中，退回原因必填。
     */
    WorkOrderDetailVO reject(Long id, String remark);
}
