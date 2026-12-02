package com.lvbosen.thermal.module.ops.workorder.service;

import com.lvbosen.thermal.module.ops.workorder.support.WorkOrderAttachmentFile;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderAttachmentVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 工单附件服务：上传、读取预览信息与删除。
 */
public interface WorkOrderAttachmentService {

    /**
     * 上传附件：校验工单存在、类型白名单与大小上限后落盘并写元数据。
     */
    WorkOrderAttachmentVO upload(Long orderId, MultipartFile file);

    /**
     * 读取附件文件信息，供预览接口输出二进制。
     */
    WorkOrderAttachmentFile loadFile(Long orderId, Long attachmentId);

    /**
     * 删除附件：逻辑删除元数据，并尽力删除物理文件。
     */
    void delete(Long orderId, Long attachmentId);
}
