package com.lvbosen.thermal.module.ops.workorder.support;

import java.nio.file.Path;

/**
 * 附件预览所需的文件信息；控制器据此设置响应头并输出二进制。
 */
public record WorkOrderAttachmentFile(Path path, String fileName, String contentType, long size) {
}
