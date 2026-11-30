package com.lvbosen.thermal.module.dispatch.enums;

/**
 * 预测模型可信结论：按回看偏差率与阈值比较得出。
 *
 * <p>绝对偏差不超过阈值为可信；不超过阈值两倍为存疑；其余为不可信。两倍关系写在
 * {@code ForecastReviewServiceImpl}，阈值本身取 {@code forecast.deviation.threshold}。</p>
 */
public enum ForecastReviewConclusion {

    TRUSTED("模型可信"),

    DOUBTFUL("模型存疑"),

    UNTRUSTED("模型不可信");

    private final String label;

    ForecastReviewConclusion(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static ForecastReviewConclusion of(String code) {
        for (ForecastReviewConclusion conclusion : values()) {
            if (conclusion.name().equals(code)) {
                return conclusion;
            }
        }
        return UNTRUSTED;
    }
}
