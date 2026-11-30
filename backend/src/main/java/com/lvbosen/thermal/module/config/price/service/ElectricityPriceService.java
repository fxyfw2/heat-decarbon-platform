package com.lvbosen.thermal.module.config.price.service;

import com.lvbosen.thermal.common.api.PageResult;
import com.lvbosen.thermal.module.config.price.dto.ElectricityPriceSaveRequest;
import com.lvbosen.thermal.module.config.price.vo.ElectricityPriceVO;

import java.time.LocalDate;

/**
 * 分时电价档案服务。
 */
public interface ElectricityPriceService {

    /**
     * 按月分页查询电价方案。
     */
    PageResult<ElectricityPriceVO> pageByMonth(String month, long pageNum, long pageSize);

    /**
     * 查询指定日期生效的电价：同月内生效日期不晚于该日的最近一版；无配置时返回 {@code null}。
     */
    ElectricityPriceVO findEffective(LocalDate date);

    /**
     * 新增电价版本；同一月份可存在多份方案，生效日期唯一。
     */
    ElectricityPriceVO create(ElectricityPriceSaveRequest request);

    /**
     * 编辑电价版本；所属月份与生效日期不可变更，被引用时拒绝。
     */
    ElectricityPriceVO update(Long id, ElectricityPriceSaveRequest request);

    /**
     * 删除电价版本；已被结算或调度数据引用时拒绝删除。
     */
    void delete(Long id);
}
