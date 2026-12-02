package com.lvbosen.thermal.module.ops.workorder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 工单详情：看板卡片字段 + 流转时间线 + 附件列表。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "工单详情")
public class WorkOrderDetailVO extends WorkOrderVO {

    @Schema(description = "流转记录，按操作时间升序")
    private List<WorkOrderFlowVO> flows;

    @Schema(description = "附件列表，按上传时间倒序")
    private List<WorkOrderAttachmentVO> attachments;
}
