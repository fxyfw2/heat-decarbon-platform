package com.lvbosen.thermal.module.settlement.service;

import com.lvbosen.thermal.common.api.PageResult;
import com.lvbosen.thermal.module.settlement.dto.SettlementMonthQuery;
import com.lvbosen.thermal.module.settlement.vo.SettlementDocumentVO;
import com.lvbosen.thermal.module.settlement.vo.SettlementListItemVO;

/**
 * 正式结算单：按月生成、历史回查与快照复现。
 */
public interface SettlementDocumentService {

    /**
     * 按自然月生成正式结算单；同月重复提交返回已有单据，不新增第二张。
     *
     * <p>生成时固化整份版面快照与三行系统明细，金额字段此后不再更新。整月缺计量数据、
     * 缺电价或未来月份均拒绝生成。</p>
     *
     * @param month 结算月份 yyyy-MM
     */
    SettlementDocumentVO generate(String month);

    /**
     * 分页查询历史正式单据，可按月份过滤。
     */
    PageResult<SettlementListItemVO> list(SettlementMonthQuery query);

    /**
     * 读取单据详情；版面来自生成时的快照，不重新计算。
     */
    SettlementDocumentVO detail(Long id);
}
