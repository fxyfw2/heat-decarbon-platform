package com.lvbosen.thermal.module.ops.health.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.ops.health.entity.OpsHealthRule;
import org.apache.ibatis.annotations.Mapper;

/**
 * 健康评分规则数据访问。
 */
@Mapper
public interface OpsHealthRuleMapper extends BaseMapper<OpsHealthRule> {
}
