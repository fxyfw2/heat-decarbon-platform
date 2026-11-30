package com.lvbosen.thermal.module.settlement.service;

import com.lvbosen.thermal.module.settlement.vo.SettlementPreviewVO;

import java.time.LocalDate;

/**
 * 结算试算服务。
 */
public interface SettlementService {

    /**
     * 按任意日期区间生成结算单预览。
     *
     * <p>起止日期都为空时默认取最新聚合日期往前 5 天；只传一个日期视为参数非法。
     * 区间缺电价或完全没有计量数据时拒绝试算，不生成金额残缺的单据。</p>
     */
    SettlementPreviewVO preview(LocalDate startDate, LocalDate endDate);
}
