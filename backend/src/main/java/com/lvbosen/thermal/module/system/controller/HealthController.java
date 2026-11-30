package com.lvbosen.thermal.module.system.controller;

import com.lvbosen.thermal.common.api.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 健康检查接口，供部署探活与联调自检使用。
 */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "健康检查", description = "服务存活探针")
public class HealthController {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @GetMapping("/health")
    @Operation(summary = "健康检查")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("status", "UP");
        data.put("application", "thermal-decarbon-platform");
        data.put("version", "1.0.0");
        data.put("time", LocalDateTime.now().format(TIME_FORMATTER));
        return Result.ok(data);
    }
}
