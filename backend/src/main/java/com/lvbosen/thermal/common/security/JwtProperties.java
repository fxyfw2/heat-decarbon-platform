package com.lvbosen.thermal.common.security;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

/**
 * JWT 配置项，集中来自 application.yml 的 thermal.jwt 前缀。
 */
@Data
@Component
@Validated
@ConfigurationProperties(prefix = "thermal.jwt")
public class JwtProperties {

    @NotBlank
    private String issuer;

    @NotBlank
    @Size(min = 32, message = "JWT 密钥长度不得少于 32 个字符")
    private String secret;

    @Min(1)
    @Max(168)
    private int expireHours = 8;
}
