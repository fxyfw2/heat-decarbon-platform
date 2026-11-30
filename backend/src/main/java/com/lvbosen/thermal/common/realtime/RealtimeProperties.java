package com.lvbosen.thermal.common.realtime;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * 实时通道配置项，集中来自 application.yml 的 thermal.realtime 前缀。
 * <p>推送间隔通过 {@code thermal.realtime.push-interval-ms} 占位符直接注入定时任务，
 * 此处只承载握手来源白名单。</p>
 */
@Data
@Component
@Validated
@ConfigurationProperties(prefix = "thermal.realtime")
public class RealtimeProperties {

    /**
     * 允许建立 WebSocket 握手的来源模式，支持通配。令牌仍由握手拦截器逐次校验。
     */
    @NotEmpty
    private List<String> allowedOriginPatterns = List.of("*");
}
