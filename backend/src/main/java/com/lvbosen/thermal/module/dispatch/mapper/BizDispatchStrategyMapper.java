package com.lvbosen.thermal.module.dispatch.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.dispatch.entity.BizDispatchStrategy;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 调度策略数据访问。
 *
 * <p>下发采用条件更新 {@code PENDING → ISSUED}，返回受影响行数；行数为 0 表示策略已被其他请求
 * 下发或状态不可下发，调用方据此跳过写入，避免重复下发产生重复执行记录。</p>
 */
@Mapper
public interface BizDispatchStrategyMapper extends BaseMapper<BizDispatchStrategy> {

    /**
     * 仅当策略仍为待确认时标记为已下发，保证并发与重复提交下的幂等。
     */
    @Update("""
            UPDATE biz_dispatch_strategy
            SET status = 'ISSUED',
                update_by = #{updateBy},
                update_time = NOW()
            WHERE id = #{id}
              AND status = 'PENDING'
              AND deleted = 0
            """)
    int markIssued(@Param("id") Long id, @Param("updateBy") Long updateBy);
}
