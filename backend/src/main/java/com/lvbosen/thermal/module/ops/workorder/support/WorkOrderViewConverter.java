package com.lvbosen.thermal.module.ops.workorder.support;

import com.lvbosen.thermal.module.ops.workorder.entity.OpsWorkOrder;
import com.lvbosen.thermal.module.ops.workorder.entity.OpsWorkOrderAttachment;
import com.lvbosen.thermal.module.ops.workorder.entity.OpsWorkOrderFlow;
import com.lvbosen.thermal.module.ops.workorder.enums.WorkOrderFlowAction;
import com.lvbosen.thermal.module.ops.workorder.enums.WorkOrderPriority;
import com.lvbosen.thermal.module.ops.workorder.enums.WorkOrderSource;
import com.lvbosen.thermal.module.ops.workorder.enums.WorkOrderStatus;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderAttachmentVO;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderDetailVO;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderFlowVO;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderVO;

import java.time.LocalDateTime;

/**
 * 工单实体到看板卡片、详情、流转与附件 VO 的转换。
 */
public final class WorkOrderViewConverter {

    private WorkOrderViewConverter() {
    }

    public static WorkOrderVO toVO(OpsWorkOrder entity) {
        return toVO(entity, LocalDateTime.now());
    }

    public static WorkOrderVO toVO(OpsWorkOrder entity, LocalDateTime now) {
        WorkOrderVO vo = new WorkOrderVO();
        fill(vo, entity, now);
        return vo;
    }

    public static WorkOrderDetailVO toDetail(OpsWorkOrder entity, LocalDateTime now) {
        WorkOrderDetailVO detail = new WorkOrderDetailVO();
        fill(detail, entity, now);
        return detail;
    }

    public static WorkOrderFlowVO toFlowVO(OpsWorkOrderFlow entity) {
        WorkOrderFlowVO vo = new WorkOrderFlowVO();
        vo.setId(entity.getId());
        vo.setAction(entity.getAction());
        vo.setActionLabel(WorkOrderFlowAction.labelOf(entity.getAction()));
        vo.setFromStatus(entity.getFromStatus());
        vo.setFromStatusLabel(WorkOrderStatus.labelOf(entity.getFromStatus()));
        vo.setToStatus(entity.getToStatus());
        vo.setToStatusLabel(WorkOrderStatus.labelOf(entity.getToStatus()));
        vo.setOperatorName(entity.getOperatorName());
        vo.setOperateTime(entity.getOperateTime());
        vo.setRemark(entity.getRemark());
        return vo;
    }

    public static WorkOrderAttachmentVO toAttachmentVO(OpsWorkOrderAttachment entity) {
        WorkOrderAttachmentVO vo = new WorkOrderAttachmentVO();
        vo.setId(entity.getId());
        vo.setFileName(entity.getFileName());
        vo.setFileSize(entity.getFileSize());
        vo.setFileType(entity.getFileType());
        vo.setUploadTime(entity.getUploadTime());
        return vo;
    }

    private static void fill(WorkOrderVO vo, OpsWorkOrder entity, LocalDateTime now) {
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
        vo.setOverdue(WorkOrderOverdue.isOverdue(entity.getStatus(), entity.getDeadline(), now));
        vo.setCreateTime(entity.getCreateTime());
    }
}
