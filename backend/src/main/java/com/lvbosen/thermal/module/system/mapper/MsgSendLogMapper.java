package com.lvbosen.thermal.module.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.system.entity.MsgSendLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 消息发送日志数据访问。
 */
@Mapper
public interface MsgSendLogMapper extends BaseMapper<MsgSendLog> {
}
