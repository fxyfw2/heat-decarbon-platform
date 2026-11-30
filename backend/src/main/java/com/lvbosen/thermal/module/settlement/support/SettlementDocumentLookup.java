package com.lvbosen.thermal.module.settlement.support;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.lvbosen.thermal.module.settlement.entity.BizSettlement;
import com.lvbosen.thermal.module.settlement.enums.SettlementType;
import com.lvbosen.thermal.module.settlement.mapper.BizSettlementMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 正式结算单查询。
 *
 * <p>普通查询与调用方共用事务；唯一键冲突后的回查必须使用独立事务：MySQL 默认
 * REPEATABLE READ 下，外层事务在预查时已建立读视图，同一事务内再次查询看不到并发请求
 * 刚提交的单据。{@code REQUIRES_NEW} 会挂起外层事务并读取最新已提交数据，保证并发重复
 * 提交也能返回已有单据。</p>
 */
@Component
@RequiredArgsConstructor
public class SettlementDocumentLookup {

    private final BizSettlementMapper settlementMapper;

    public BizSettlement findByMonth(String periodMonth) {
        return queryByMonth(periodMonth);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public BizSettlement findCommittedByMonth(String periodMonth) {
        return queryByMonth(periodMonth);
    }

    private BizSettlement queryByMonth(String periodMonth) {
        return settlementMapper.selectOne(Wrappers.<BizSettlement>lambdaQuery()
                .eq(BizSettlement::getSettlementType, SettlementType.MONTH.name())
                .eq(BizSettlement::getPeriodMonth, periodMonth)
                .last("LIMIT 1"));
    }
}
