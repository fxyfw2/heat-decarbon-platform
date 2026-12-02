package com.lvbosen.thermal.module.ops.workorder.support;

import com.lvbosen.thermal.module.ops.workorder.entity.OpsWorkOrder;
import com.lvbosen.thermal.module.ops.workorder.enums.WorkOrderPriority;
import com.lvbosen.thermal.module.ops.workorder.enums.WorkOrderSource;
import com.lvbosen.thermal.module.ops.workorder.enums.WorkOrderStatus;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderVO;

/**
 * 工单实体到看板卡片的转换。
 */
public final class WorkOrderViewConverter {

    private WorkOrderViewConverter() {
    }

    public static WorkOrderVO toVO(OpsWorkOrder entity) {
        WorkOrderVO vo = new WorkOrderVO();
        vo.setId(entity.getId());
        vo.setOrderNo(entity.getOrderNo());
        vo.setDeviceId(entity.getDeviceId());
        vo.setDeviceName(entity.getDeviceName());
        vo.setTitle(entity.getTitle());
        vo.setDescription(entity.getDescription());
        vo.setSource(entity.getOrderSource());
        vo.setSourceLabel(WorkOrderSource.labelOf(entity.getOrderSource()));
        vo.setStatus(entity.getStatus());
        vo.setStatusLabel(WorkOrderStatus.labelOf(entity.getStatus()));
        vo.setPriority(entity.getPriority());
        vo.setPriorityLabel(WorkOrderPriority.labelOf(entity.getPriority()));
        vo.setAssignee(entity.getAssignee());
        vo.setCreatorName(entity.getCreatorName());
        vo.setDeadline(entity.getDeadline());
        vo.setAcceptTime(entity.getAcceptTime());
        vo.setFinishTime(entity.getFinishTime());
        vo.setCloseTime(entity.getCloseTime());
        vo.setCostHours(entity.getCostHours());
        vo.setOverdue(Integer.valueOf(1).equals(entity.getOverdueFlag())
                && !WorkOrderStatus.CLOSED.name().equals(entity.getStatus()));
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }
}
