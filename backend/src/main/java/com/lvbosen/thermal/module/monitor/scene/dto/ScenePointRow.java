package com.lvbosen.thermal.module.monitor.scene.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 3D 组态测点行：测点定义左连接最新值，未采集时值与时间均为空。
 */
@Data
public class ScenePointRow {

    private Long deviceId;

    private String pointCode;

    private String pointName;

    private String pointType;

    private String unit;

    private BigDecimal pointValue;

    private LocalDateTime ts;

    /**
     * 数据质量：1 正常，0 异常；无最新值时为 null。
     */
    private Integer quality;
}
