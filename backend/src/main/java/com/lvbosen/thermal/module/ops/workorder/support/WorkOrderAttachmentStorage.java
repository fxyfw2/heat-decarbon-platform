package com.lvbosen.thermal.module.ops.workorder.support;

import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 工单附件本地磁盘存取。
 * <p>文件按上传月份分目录，并以随机文件名落盘；数据库只保存相对路径，
 * 读取时再次校验解析结果必须位于配置根目录内，避免路径穿越。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WorkOrderAttachmentStorage {

    private static final DateTimeFormatter DIRECTORY_FORMAT = DateTimeFormatter.ofPattern("yyyyMM");

    private static final Map<String, String> CONTENT_TYPES = Map.of(
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "png", "image/png",
            "webp", "image/webp",
            "gif", "image/gif",
            "pdf", "application/pdf");

    private final WorkOrderAttachmentProperties properties;

    /**
     * 保存上传文件，返回绝对路径与相对根目录的路径。
     */
    public StoredFile store(MultipartFile file, String extension) {
        Path root = root();
        Path directory = root.resolve(LocalDate.now().format(DIRECTORY_FORMAT)).normalize();
        Path target = null;
        try {
            Files.createDirectories(directory);
            String fileName = UUID.randomUUID().toString().replace("-", "")
                    + "." + extension.toLowerCase(Locale.ROOT);
            target = directory.resolve(fileName).normalize();
            if (!target.startsWith(root)) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "附件存储路径不合法");
            }
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
            }
            String relativePath = root.relativize(target).toString().replace('\\', '/');
            return new StoredFile(target, relativePath);
        } catch (IOException ex) {
            if (target != null) {
                deleteQuietly(target);
            }
            log.error("附件保存失败：{}", ex.getMessage(), ex);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "附件保存失败，请稍后重试");
        }
    }

    /**
     * 把数据库中的相对路径解析为绝对路径，并校验未逃逸根目录。
     */
    public Path resolve(String relativePath) {
        Path root = root();
        Path target = root.resolve(relativePath).normalize();
        if (!target.startsWith(root)) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "附件存储路径不合法");
        }
        return target;
    }

    public void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ex) {
            log.warn("附件物理文件删除失败：path={}, message={}", path, ex.getMessage());
        }
    }

    public static String contentTypeOf(String extension) {
        if (extension == null) {
            return "application/octet-stream";
        }
        return CONTENT_TYPES.getOrDefault(extension.toLowerCase(Locale.ROOT),
                "application/octet-stream");
    }

    private Path root() {
        return Paths.get(properties.getRoot()).toAbsolutePath().normalize();
    }

    /**
     * 落盘结果：绝对路径与相对根目录路径。
     */
    public record StoredFile(Path path, String relativePath) {
    }
}
