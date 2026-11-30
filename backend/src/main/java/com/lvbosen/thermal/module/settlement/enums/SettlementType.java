package com.lvbosen.thermal.module.settlement.enums;

/**
 * 结算单类型，与 {@code biz_settlement.settlement_type} 的取值一致。
 */
public enum SettlementType {

    /**
     * 对账查询的区间试算，不落库。
     */
    RANGE("区间试算"),

    /**
     * 对账结算的月度正式单据，落库并固化快照。
     */
    MONTH("月度正式");

    private final String label;

    SettlementType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
