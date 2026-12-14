package com.lvbosen.thermal.module.subscription.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.module.subscription.entity.MsgSubscriptionReceiver;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 订阅接收人数据访问。
 */
@Mapper
public interface MsgSubscriptionReceiverMapper extends BaseMapper<MsgSubscriptionReceiver> {

    /**
     * 按订阅读取接收人，顺序与页面回显一致。
     */
    default List<MsgSubscriptionReceiver> selectBySubscriptionId(Long subscriptionId) {
        return selectList(Wrappers.<MsgSubscriptionReceiver>lambdaQuery()
                .eq(MsgSubscriptionReceiver::getSubscriptionId, subscriptionId)
                .orderByAsc(MsgSubscriptionReceiver::getSortNo)
                .orderByAsc(MsgSubscriptionReceiver::getId));
    }
}
