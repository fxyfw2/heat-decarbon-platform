package com.lvbosen.thermal.module.ops.workorder.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 健康预警转单内部入参。
 *
 * <p>标题与描述由设备健康服务按最新评估生成，来源固定为 {@code HEALTH_WARNING}；
 * 该 DTO 不直接暴露给前端，避免调用方伪造来源或评分。</p>
 */
@Data
public class HealthWorkOrderCreateRequest {

    private Long deviceId;

    private String title;

    private String description;

    private String assignee;

    private String priority;

    private LocalDateTime deadline;

    private String remark;
}
