/**
 * 分析页统一时间粒度，与后端 TimeGranularity 对应。
 * 分时能耗、能耗数据与运行数据共用同一套粒度与区间口径。
 */
export type TimeGranularity = 'HOUR' | 'DAY' | 'MONTH'
