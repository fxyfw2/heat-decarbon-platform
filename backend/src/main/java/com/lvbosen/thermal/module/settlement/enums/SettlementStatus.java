package com.lvbosen.thermal.module.settlement.enums;

/**
 * 结算单状态：正式单据生成即 OFFICIAL，邮件发送成功后置为 SENT。
 *
 * <p>状态只允许随邮件发送向前流转，不允许回退；金额与明细在生成后不再更新，
 * 发送失败时保持 OFFICIAL，便于重新投递。</p>
 */
public enum SettlementStatus {

    DRAFT("草稿"),

    OFFICIAL("已生成"),

    SENT("已发送");

    private final String label;

    SettlementStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * 按状态码取展示文案；未知状态原样返回，避免历史数据导致页面空白。
     */
    public static String labelOf(String code) {
        if (code == null) {
            return "";
        }
        for (SettlementStatus status : values()) {
            if (status.name().equals(code)) {
                return status.label;
            }
        }
        return code;
    }
}
