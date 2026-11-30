package com.lvbosen.thermal.module.config.price;

/**
 * 电价配置校验用的公共正则，避免入参与查询参数各写一份。
 */
public final class PriceRegex {

    /**
     * 所属月份：2000-01 至 2099-12。
     */
    public static final String MONTH = "^(20\\d{2})-(0[1-9]|1[0-2])$";

    private PriceRegex() {
    }
}
