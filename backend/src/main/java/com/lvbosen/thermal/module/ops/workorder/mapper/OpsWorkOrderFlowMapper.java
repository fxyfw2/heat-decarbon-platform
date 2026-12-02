package com.lvbosen.thermal.module.ops.workorder.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.ops.workorder.entity.OpsWorkOrderFlow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 工单流转记录数据访问。
 */
@Mapper
public interface OpsWorkOrderFlowMapper extends BaseMapper<OpsWorkOrderFlow> {

    /**
     * 最近一次流转动作，用于判断处理中工单是否已点击“开始处理”。
     */
    @Select("""
            SELECT *
            FROM ops_work_order_flow
            WHERE order_id = #{orderId}
              AND deleted = 0
            ORDER BY operate_time DESC, id DESC
            LIMIT 1
            """)
    OpsWorkOrderFlow selectLatest(@Param("orderId") Long orderId);
}
