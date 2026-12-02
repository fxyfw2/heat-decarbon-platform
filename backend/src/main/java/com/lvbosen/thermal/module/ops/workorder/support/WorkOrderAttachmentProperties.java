package com.lvbosen.thermal.module.ops.workorder.support;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.util.unit.DataSize;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Locale;

/**
 * 工单附件配置：本地根目录、单文件大小上限与扩展名白名单。
 * <p>附件不引入对象存储，按项目 ADR-0001 使用本地目录；根目录可用环境变量覆盖。</p>
 */
@Data
@Component
@Validated
@ConfigurationProperties(prefix = "thermal.attachment")
public class WorkOrderAttachmentProperties {

    @NotBlank
    private String root = "./data/attachments";

    @NotNull
    private DataSize maxSize = DataSize.ofMegabytes(10);

    private List<String> allowedExtensions = List.of("jpg", "jpeg", "png", "webp", "gif", "pdf");

    /**
     * 扩展名是否在白名单内，忽略大小写。
     */
    public boolean allowsExtension(String extension) {
        if (!StringUtils.hasText(extension) || allowedExtensions == null) {
            return false;
        }
        return allowedExtensions.stream()
                .anyMatch(item -> item != null && item.trim().equalsIgnoreCase(extension.trim()));
    }

    /**
     * 白名单展示文案，用于错误提示。
     */
    public String allowedLabel() {
        if (allowedExtensions == null || allowedExtensions.isEmpty()) {
            return "";
        }
        return allowedExtensions.stream()
                .filter(StringUtils::hasText)
                .map(item -> item.trim().toUpperCase(Locale.ROOT))
                .distinct()
                .reduce((left, right) -> left + "/" + right)
                .orElse("");
    }
}
