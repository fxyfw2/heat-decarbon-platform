package com.lvbosen.thermal.module.ops.workorder.service.impl;

import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.common.security.SecurityUtils;
import com.lvbosen.thermal.module.ops.workorder.entity.OpsWorkOrder;
import com.lvbosen.thermal.module.ops.workorder.entity.OpsWorkOrderAttachment;
import com.lvbosen.thermal.module.ops.workorder.mapper.OpsWorkOrderAttachmentMapper;
import com.lvbosen.thermal.module.ops.workorder.mapper.OpsWorkOrderMapper;
import com.lvbosen.thermal.module.ops.workorder.service.WorkOrderAttachmentService;
import com.lvbosen.thermal.module.ops.workorder.support.WorkOrderAttachmentFile;
import com.lvbosen.thermal.module.ops.workorder.support.WorkOrderAttachmentProperties;
import com.lvbosen.thermal.module.ops.workorder.support.WorkOrderAttachmentStorage;
import com.lvbosen.thermal.module.ops.workorder.support.WorkOrderViewConverter;
import com.lvbosen.thermal.module.ops.workorder.vo.WorkOrderAttachmentVO;
import com.lvbosen.thermal.module.system.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Locale;

/**
 * 工单附件实现：类型白名单、大小上限、随机文件名落盘与逻辑删除。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkOrderAttachmentServiceImpl implements WorkOrderAttachmentService {

    private static final String LOG_MODULE = "设备运维";

    private static final int FILE_NAME_MAX_LENGTH = 255;

    private final OpsWorkOrderMapper workOrderMapper;

    private final OpsWorkOrderAttachmentMapper attachmentMapper;

    private final WorkOrderAttachmentProperties properties;

    private final WorkOrderAttachmentStorage storage;

    private final OperationLogService operationLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkOrderAttachmentVO upload(Long orderId, MultipartFile file) {
        OpsWorkOrder order = requireOrder(orderId);
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "请选择要上传的附件");
        }
        String fileName = normalizeFileName(file.getOriginalFilename());
        String extension = extensionOf(fileName);
        if (!properties.allowsExtension(extension)) {
            throw new BusinessException(ErrorCode.PARAM_INVALID,
                    "附件类型不合法，仅支持 " + properties.allowedLabel());
        }
        long maxBytes = properties.getMaxSize().toBytes();
        if (file.getSize() > maxBytes) {
            throw new BusinessException(ErrorCode.PARAM_INVALID,
                    "附件大小不能超过 " + formatSize(maxBytes));
        }

        WorkOrderAttachmentStorage.StoredFile stored = storage.store(file, extension);
        OpsWorkOrderAttachment entity = new OpsWorkOrderAttachment();
        entity.setOrderId(orderId);
        entity.setFileName(fileName);
        entity.setFilePath(stored.relativePath());
        entity.setFileSize(file.getSize());
        entity.setFileType(WorkOrderAttachmentStorage.contentTypeOf(extension));
        entity.setUploadBy(SecurityUtils.getUserId());
        entity.setUploadTime(LocalDateTime.now());
        try {
            attachmentMapper.insert(entity);
        } catch (RuntimeException ex) {
            storage.deleteQuietly(stored.path());
            throw ex;
        }

        operationLogService.recordSuccess(LOG_MODULE, "上传工单附件",
                "工单 " + order.getOrderNo() + "，附件 " + fileName
                        + "，大小 " + formatSize(file.getSize()));
        log.info("上传工单附件：orderNo={}, file={}, size={}",
                order.getOrderNo(), fileName, file.getSize());
        return WorkOrderViewConverter.toAttachmentVO(entity);
    }

    @Override
    public WorkOrderAttachmentFile loadFile(Long orderId, Long attachmentId) {
        OpsWorkOrderAttachment attachment = requireAttachment(orderId, attachmentId);
        Path path = storage.resolve(attachment.getFilePath());
        if (!Files.isRegularFile(path)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "附件文件不存在");
        }
        String contentType = StringUtils.hasText(attachment.getFileType())
                ? attachment.getFileType()
                : WorkOrderAttachmentStorage.contentTypeOf(extensionOf(attachment.getFileName()));
        return new WorkOrderAttachmentFile(path, attachment.getFileName(), contentType,
                attachment.getFileSize() == null ? 0L : attachment.getFileSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long orderId, Long attachmentId) {
        OpsWorkOrder order = requireOrder(orderId);
        OpsWorkOrderAttachment attachment = requireAttachment(orderId, attachmentId);
        attachmentMapper.deleteById(attachmentId);
        Path path = storage.resolve(attachment.getFilePath());
        storage.deleteQuietly(path);
        operationLogService.recordSuccess(LOG_MODULE, "删除工单附件",
                "工单 " + order.getOrderNo() + "，附件 " + attachment.getFileName());
        log.info("删除工单附件：orderNo={}, attachmentId={}, file={}",
                order.getOrderNo(), attachmentId, attachment.getFileName());
    }

    private OpsWorkOrder requireOrder(Long orderId) {
        OpsWorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "工单不存在");
        }
        return order;
    }

    private OpsWorkOrderAttachment requireAttachment(Long orderId, Long attachmentId) {
        OpsWorkOrderAttachment attachment = attachmentMapper.selectById(attachmentId);
        if (attachment == null || !orderId.equals(attachment.getOrderId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "附件不存在");
        }
        return attachment;
    }

    private static String normalizeFileName(String originalName) {
        if (!StringUtils.hasText(originalName)) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "附件文件名不能为空");
        }
        String cleaned;
        try {
            cleaned = StringUtils.cleanPath(originalName.trim());
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "附件文件名不合法");
        }
        int separator = Math.max(cleaned.lastIndexOf('/'), cleaned.lastIndexOf('\\'));
        if (separator >= 0) {
            cleaned = cleaned.substring(separator + 1);
        }
        if (!StringUtils.hasText(cleaned) || "..".equals(cleaned)) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "附件文件名不合法");
        }
        if (cleaned.length() > FILE_NAME_MAX_LENGTH) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "附件文件名过长");
        }
        return cleaned;
    }

    private static String extensionOf(String fileName) {
        String extension = StringUtils.getFilenameExtension(fileName);
        return extension == null ? "" : extension.toLowerCase(Locale.ROOT);
    }

    private static String formatSize(long bytes) {
        if (bytes >= 1024L * 1024L) {
            return (bytes / (1024L * 1024L)) + " MB";
        }
        if (bytes >= 1024L) {
            return (bytes / 1024L) + " KB";
        }
        return bytes + " B";
    }
}
