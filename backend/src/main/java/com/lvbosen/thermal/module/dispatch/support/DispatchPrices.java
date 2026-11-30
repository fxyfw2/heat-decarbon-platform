package com.lvbosen.thermal.module.dispatch.support;

import com.lvbosen.thermal.module.config.price.vo.ElectricityPriceVO;

import java.math.BigDecimal;

/**
 * 档位到电价档案字段的映射，指标卡与节费估算共用，避免两处 switch 漂移。
 */
public final class DispatchPrices {

    private DispatchPrices() {
    }

    public static BigDecimal of(PriceTier tier, ElectricityPriceVO price) {
        return switch (tier) {
            case SHARP -> DispatchMath.nvl(price.getSharpPrice());
            case PEAK -> DispatchMath.nvl(price.getPeakPrice());
            case FLAT -> DispatchMath.nvl(price.getFlatPrice());
            case VALLEY -> DispatchMath.nvl(price.getValleyPrice());
            case DEEP_VALLEY -> DispatchMath.nvl(price.getDeepValleyPrice());
        };
    }
}
