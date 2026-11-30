package com.lvbosen.thermal.module.config.boiler.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalTime;

/**
 * 电锅炉允许运行时段：整表保存一份当前生效的时段快照。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("cfg_boiler_period")
public class CfgBoilerPeriod extends BaseEntity {

    /**
     * 开始时段（含）。
     */
    private LocalTime startTime;

    /**
     * 结束时段（不含）；小于开始时段表示跨零点，如 22:00-13:50。
     */
    private LocalTime endTime;

    /**
     * 是否运行：true 运行，false 停运。
     */
    private Boolean running;

    /**
     * 展示顺序，从 1 开始。
     */
    private Integer sortNo;

    /**
     * 状态：1 生效，0 停用；整份快照保存时新写入行恒为 1，旧快照由逻辑删除标记保留。
     */
    private Integer status;

    private String remark;
}
