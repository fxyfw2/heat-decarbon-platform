package com.lvbosen.thermal.module.subscription.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.subscription.entity.MsgSubscription;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报表订阅数据访问。
 */
@Mapper
public interface MsgSubscriptionMapper extends BaseMapper<MsgSubscription> {
}
