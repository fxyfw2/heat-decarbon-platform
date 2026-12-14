import service, { http } from '@/api/request'
import type { CarbonBenchmark, CarbonTrend, CarbonYearly } from '@/types/carbon'

/**
 * 四项年度指标；年份缺省时后端取最新有聚合数据的年度。
 */
export function getCarbonYearly(year?: number): Promise<CarbonYearly> {
  return http.get<CarbonYearly>('/carbon/yearly', year ? { year } : undefined)
}

/**
 * 统计年度 1 至 12 月的供热量、减碳量与排放点位。
 */
export function getCarbonTrend(year?: number): Promise<CarbonTrend> {
  return http.get<CarbonTrend>('/carbon/trend', year ? { year } : undefined)
}

/**
 * 12 个月能效对标与当月四维雷达。
 */
export function getCarbonBenchmark(year?: number): Promise<CarbonBenchmark> {
  return http.get<CarbonBenchmark>('/carbon/benchmark', year ? { year } : undefined)
}

/**
 * 导出年度减碳报告：返回二进制流，由页面触发下载；文件名由服务端按年份生成。
 */
export async function exportCarbonReport(year?: number): Promise<Blob> {
  const response = await service.post<Blob>('/carbon/report/export', { year }, {
    responseType: 'blob'
  })
  return response.data
}
