package com.lvbosen.thermal.module.config.price.converter;

import com.lvbosen.thermal.module.config.price.entity.CfgElectricityPrice;
import com.lvbosen.thermal.module.config.price.vo.ElectricityPriceVO;
import org.mapstruct.Mapper;

/**
 * 电价档案到对外视图的转换。
 */
@Mapper(componentModel = "spring")
public interface ElectricityPriceConverter {

    ElectricityPriceVO toVO(CfgElectricityPrice entity);
}
