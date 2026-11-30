package com.lvbosen.thermal.module.device.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备类型字典：热泵、电锅炉、循环泵、余热回收、蓄热罐等。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dev_device_type")
public class DevDeviceType extends BaseEntity {

    /**
     * 类型编码：HEAT_PUMP / BOILER / CIRCULATOR / WASTE_HEAT / TANK 等。
     */
    private String typeCode;

    private String typeName;

    /**
     * 图标标识，供前端设备树与 3D 场景使用。
     */
    private String icon;

    private Integer sortNo;

    /**
     * 状态：1 启用，0 停用。
     */
    private Integer status;
}
