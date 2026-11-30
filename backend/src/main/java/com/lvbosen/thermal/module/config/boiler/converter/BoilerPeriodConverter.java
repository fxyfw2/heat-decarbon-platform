package com.lvbosen.thermal.module.config.boiler.converter;

import com.lvbosen.thermal.module.config.boiler.entity.CfgBoilerPeriod;
import com.lvbosen.thermal.module.config.boiler.vo.BoilerPeriodVO;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * 电锅炉运行时段到对外视图的转换。
 */
@Mapper(componentModel = "spring")
public interface BoilerPeriodConverter {

    BoilerPeriodVO toVO(CfgBoilerPeriod entity);

    List<BoilerPeriodVO> toVOList(List<CfgBoilerPeriod> entities);
}
