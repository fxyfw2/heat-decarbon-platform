package com.lvbosen.thermal.module.ops.health.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 设备健康列表行。
 */
@Data
@Schema(description = "设备健康列表行")
public class HealthDeviceVO {

    @Schema(description = "设备 ID", example = "8")
    private Long deviceId;

    @Schema(description = "设备编码", example = "HP-001")
    private String deviceCode;

    @Schema(description = "设备名称", example = "高温热泵机组")
    private String deviceName;

    @Schema(description = "型号", example = "HTHP-1200")
    private String model;

    @Schema(description = "安装日期", example = "2024-06-15")
    private LocalDate installDate;

    @Schema(description = "设备类型编码", example = "HEAT_PUMP")
    private String typeCode;

    @Schema(description = "设备类型名称", example = "高温热泵")
    private String typeName;

    @Schema(description = "安装位置", example = "G 区热泵机房")
    private String location;

    @Schema(description = "运行状态：RUNNING / STOPPED / MAINTENANCE", example = "RUNNING")
    private String runStatus;

    @Schema(description = "评估日期", example = "2026-11-30")
    private LocalDate assessDate;

    @Schema(description = "健康分", example = "92.24")
    private BigDecimal healthScore;

    @Schema(description = "分级编码：GREEN / YELLOW / RED", example = "GREEN")
    private String band;

    @Schema(description = "分级名称", example = "健康")
    private String bandLabel;

    @Schema(description = "累计运行时长（小时）", example = "19480.00")
    private BigDecimal runningHours;

    @Schema(description = "累计启停次数", example = "198")
    private Integer startStopCount;

    @Schema(description = "当前效率；热泵为 COP，其余为 0-1 比值", example = "4.40")
    private BigDecimal efficiencyCurrent;

    @Schema(description = "额定效率，口径与当前效率一致", example = "4.60")
    private BigDecimal efficiencyRated;

    @Schema(description = "效率单位：COP 或 %", example = "COP")
    private String efficiencyUnit;

    @Schema(description = "剩余寿命（年）", example = "11.8")
    private BigDecimal remainingLifeYears;

    @Schema(description = "运维建议")
    private String suggestion;

    @Schema(description = "劣化描述，用于预警卡")
    private String degradation;

    @Schema(description = "是否低于当前低分阈值", example = "false")
    private boolean lowScoreWarning;

    @Schema(description = "当前生效的低分阈值", example = "70.00")
    private BigDecimal lowScoreThreshold;

    @Schema(description = "该设备未闭环的健康预警工单号；无则为空", example = "GD-20261130-001")
    private String openWorkOrderNo;
}
