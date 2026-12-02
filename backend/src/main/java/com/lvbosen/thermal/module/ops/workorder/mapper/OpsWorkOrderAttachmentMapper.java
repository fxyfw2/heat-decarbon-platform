package com.lvbosen.thermal.module.ops.workorder.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lvbosen.thermal.module.ops.workorder.entity.OpsWorkOrderAttachment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工单附件数据访问。
 */
@Mapper
public interface OpsWorkOrderAttachmentMapper extends BaseMapper<OpsWorkOrderAttachment> {
}
