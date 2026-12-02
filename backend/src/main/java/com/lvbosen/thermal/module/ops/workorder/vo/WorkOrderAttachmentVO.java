package com.lvbosen.thermal.module.ops.workorder.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工单附件元数据；文件内容由预览接口按二进制返回。
 */
@Data
@Schema(description = "工单附件")
public class WorkOrderAttachmentVO {

    @Schema(description = "附件 ID")
    private Long id;

    @Schema(description = "原文件名", example = "压缩机振动照片.jpg")
    private String fileName;

    @Schema(description = "文件大小（字节）", example = "1048576")
    private Long fileSize;

    @Schema(description = "文件类型", example = "image/jpeg")
    private String fileType;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "上传时间")
    private LocalDateTime uploadTime;
}
