package com.lvbosen.thermal.module.analysis.energy.support;

import com.lvbosen.thermal.common.api.ErrorCode;
import com.lvbosen.thermal.common.exception.BusinessException;
import com.lvbosen.thermal.module.analysis.energy.EnergyGranularity;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * 能耗分析查询区间的公共口径。
 *
 * <p>分时能耗与能耗数据共用同一套粒度默认值与区间上限，避免两个页面
 * 出现“时粒度天数不同”这类隐性差异。服务端是最终校验方，前端只做即时提示。</p>
 */
public final class EnergyRanges {

    private EnergyRanges() {
    }

    /**
     * 粒度为空时按日粒度处理，与页面默认选中“日”一致。
     */
    public static EnergyGranularity normalize(EnergyGranularity granularity) {
        return granularity == null ? EnergyGranularity.DAY : granularity;
    }

    /**
     * 校验日期区间与粒度；区间上限按最坏情况（逐小时）控制单次查询规模。
     */
    public static void validate(LocalDate start, LocalDate end, EnergyGranularity granularity) {
        if (start == null || end == null) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "请选择查询日期区间");
        }
        if (start.isAfter(end)) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "开始日期不能晚于结束日期");
        }

        long days = ChronoUnit.DAYS.between(start, end) + 1;
        switch (normalize(granularity)) {
            case HOUR -> {
                if (days > EnergyConstants.HOUR_MAX_DAYS) {
                    throw new BusinessException(ErrorCode.PARAM_INVALID, "时粒度查询区间不能超过 31 天");
                }
            }
            case DAY -> {
                if (days > EnergyConstants.DAY_MAX_DAYS) {
                    throw new BusinessException(ErrorCode.PARAM_INVALID, "日粒度查询区间不能超过 366 天");
                }
            }
            case MONTH -> {
                long months = ChronoUnit.MONTHS.between(
                        start.withDayOfMonth(1), end.withDayOfMonth(1)) + 1;
                if (months > EnergyConstants.MONTH_MAX_MONTHS) {
                    throw new BusinessException(ErrorCode.PARAM_INVALID, "月粒度查询区间不能超过 60 个月");
                }
            }
        }
    }
}
