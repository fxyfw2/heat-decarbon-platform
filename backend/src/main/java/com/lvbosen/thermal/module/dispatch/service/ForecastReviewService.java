package com.lvbosen.thermal.module.dispatch.service;

import com.lvbosen.thermal.module.dispatch.vo.ForecastReviewVO;

import java.time.LocalDate;

/**
 * T+1 回看服务：预测热量与实际热量对比，输出偏差率与模型可信结论。
 */
public interface ForecastReviewService {

    /**
     * 查询指定预测日的回看；缺省取昨天。记录缺失且数据齐全时补算并落库。
     */
    ForecastReviewVO get(LocalDate date);

    /**
     * 生成（或刷新）指定预测日的回看并落库；预测不足 96 点或实测不足 24 小时行时跳过。
     *
     * @return 1 表示已写入，0 表示跳过
     */
    int generate(LocalDate date);
}
