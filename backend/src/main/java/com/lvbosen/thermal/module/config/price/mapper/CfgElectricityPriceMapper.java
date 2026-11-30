package com.lvbosen.thermal.module.config.price.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.config.price.entity.CfgElectricityPrice;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;

/**
 * 分时电价档案数据访问。
 */
@Mapper
public interface CfgElectricityPriceMapper extends BaseMapper<CfgElectricityPrice> {

    /**
     * 统计与指定月份重叠的结算单数量（含区间试算单）。
     * <p>采用保守口径：试算单与草稿单同样视为引用，避免历史口径被改写。</p>
     */
    @Select("SELECT COUNT(1) FROM biz_settlement WHERE deleted = 0 "
            + "AND (period_month = #{month} "
            + "OR (period_start <= #{monthEnd} AND period_end >= #{monthStart}))")
    int countSettlementReferences(@Param("month") String month,
                                  @Param("monthStart") LocalDate monthStart,
                                  @Param("monthEnd") LocalDate monthEnd);

    /**
     * 统计指定月份内已生成的调度策略数量。
     * <p>未下发与已取消策略同样计入，保持与结算引用一致的保守口径。</p>
     */
    @Select("SELECT COUNT(1) FROM biz_dispatch_strategy WHERE deleted = 0 "
            + "AND strategy_date >= #{monthStart} AND strategy_date < #{nextMonthStart}")
    int countDispatchReferences(@Param("monthStart") LocalDate monthStart,
                                @Param("nextMonthStart") LocalDate nextMonthStart);

    /**
     * 物理删除电价档案。
     * <p>表上存在 price_month 唯一键，逻辑删除会占用该月份并导致无法重新建档；
     * 电价档案仅在未被结算或调度引用时允许删除，因此采用物理删除。</p>
     */
    @Delete("DELETE FROM cfg_electricity_price WHERE id = #{id}")
    int physicalDeleteById(@Param("id") Long id);
}
