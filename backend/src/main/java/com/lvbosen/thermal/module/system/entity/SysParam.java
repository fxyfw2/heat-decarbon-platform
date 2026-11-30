package com.lvbosen.thermal.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 通用参数：分成比例、折算系数、排放因子、算法阈值等可配置项。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_param")
public class SysParam extends BaseEntity {

    private String paramGroup;

    private String paramKey;

    private String paramValue;

    private String paramName;

    private String unit;

    /**
     * 值类型：NUMBER / STRING / JSON。
     */
    private String valueType;

    private String remark;
}
