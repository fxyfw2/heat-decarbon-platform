package com.lvbosen.thermal.module.ops.workorder.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 工单附件：原文件名、相对存储路径、大小与上传信息。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ops_work_order_attachment")
public class OpsWorkOrderAttachment extends BaseEntity {

    private Long orderId;

    private String fileName;

    /**
     * 相对附件根目录的路径，形如 202612/uuid.jpg；不落绝对路径，便于迁移存储目录。
     */
    private String filePath;

    private Long fileSize;

    private String fileType;

    private Long uploadBy;

    private LocalDateTime uploadTime;
}
