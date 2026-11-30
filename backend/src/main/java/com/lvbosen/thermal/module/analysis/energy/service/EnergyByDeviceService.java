package com.lvbosen.thermal.module.analysis.energy.service;

import com.lvbosen.thermal.module.analysis.energy.dto.EnergyByDeviceFilter;
import com.lvbosen.thermal.module.analysis.energy.dto.EnergyByDeviceQuery;
import com.lvbosen.thermal.module.analysis.energy.vo.EnergyByDeviceMatrixVO;
import com.lvbosen.thermal.module.device.vo.DeviceOptionVO;

import java.util.List;

/**
 * 能耗数据宽表查询服务。
 */
public interface EnergyByDeviceService {

    /**
     * 查询配置了电量测点的设备，供能耗数据页设备下拉使用。
     */
    List<DeviceOptionVO> listDeviceOptions();

    /**
     * 分页查询宽表：列来自设备配置，行按时间倒序，末列为系统总表。
     */
    EnergyByDeviceMatrixVO page(EnergyByDeviceQuery query);

    /**
     * 按当前筛选条件查询全部行，供 Excel 导出使用。
     */
    EnergyByDeviceMatrixVO listForExport(EnergyByDeviceFilter filter);
}
