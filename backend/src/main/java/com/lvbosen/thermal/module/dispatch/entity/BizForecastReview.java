package com.lvbosen.thermal.module.dispatch.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lvbosen.thermal.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * T+1 回看：把某一预测日的 96 点预测热量与该日实际热量对比，给出偏差率与模型结论。
 *
 * <p>每个预测日只保留一条回看记录（唯一键 {@code review_date}），由 00:10 定时任务生成，
 * 页面查询时若记录缺失则按同一口径补算并落库。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_forecast_review")
public class BizForecastReview extends BaseEntity {

    /**
     * 被回看的预测日。
     */
    private LocalDate reviewDate;

    private BigDecimal predictedHeatGj;

    private BigDecimal actualHeatGj;

    /**
     * 有符号偏差率：(实际 − 预测) ÷ 预测。
     */
    private BigDecimal deviationRate;

    /**
     * 模型结论，见 {@link com.lvbosen.thermal.module.dispatch.enums.ForecastReviewConclusion}。
     */
    private String conclusion;

    /**
     * 生成该结论时生效的可信阈值，留档避免阈值调整后历史结论无法解释。
     */
    private BigDecimal threshold;

    private String remark;
}
