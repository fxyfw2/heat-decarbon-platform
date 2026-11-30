package com.lvbosen.thermal.module.analysis.energy.service;

import com.lvbosen.thermal.common.api.PageResult;
import com.lvbosen.thermal.module.analysis.energy.dto.TimeSharingEnergyFilter;
import com.lvbosen.thermal.module.analysis.energy.dto.TimeSharingEnergyQuery;
import com.lvbosen.thermal.module.analysis.energy.vo.TimeSharingEnergyVO;
import com.lvbosen.thermal.module.device.vo.DeviceOptionVO;

import java.util.List;

/**
 * 分时能耗查询服务。
 */
public interface TimeSharingEnergyService {

    /**
     * 查询配置了电量测点的设备选项。
     */
    List<DeviceOptionVO> listDeviceOptions();

    /**
     * 按设备、粒度与日期区间分页查询分时能耗。
     */
    PageResult<TimeSharingEnergyVO> page(TimeSharingEnergyQuery query);

    /**
     * 按当前筛选条件导出全部行（不分页）。
     */
    List<TimeSharingEnergyVO> listForExport(TimeSharingEnergyFilter filter);
}
