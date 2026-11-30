package com.lvbosen.thermal.module.config.boiler.service;

import com.lvbosen.thermal.module.config.boiler.dto.BoilerPeriodItem;
import com.lvbosen.thermal.module.config.boiler.vo.BoilerPeriodVO;

import java.util.List;

/**
 * 电锅炉运行时段服务。
 */
public interface BoilerPeriodService {

    /**
     * 读取当前生效的运行时段，按配置顺序返回。
     * <p>不做缓存，直接查询数据库；保存事务提交后，优化调度侧再次调用即可拿到最新生效版本。</p>
     */
    List<BoilerPeriodVO> listEffective();

    /**
     * 整份替换保存运行时段：先校验起止时间与重叠，再清空旧快照并写入新快照。
     */
    List<BoilerPeriodVO> save(List<BoilerPeriodItem> periods);
}
