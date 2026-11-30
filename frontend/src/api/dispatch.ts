import { http } from '@/api/request'
import type { DispatchIndicators, LoadForecastData } from '@/types/dispatch'

/**
 * 查询优化调度四项指标；指标固定当天，不接受日期参数。
 */
export function getDispatchIndicators(): Promise<DispatchIndicators> {
  return http.get<DispatchIndicators>('/dispatch/indicators')
}

/**
 * 查询 24 小时预测、实测与电价曲线；不传日期时后端取当天。
 */
export function getLoadForecast(date?: string): Promise<LoadForecastData> {
  return http.get<LoadForecastData>('/dispatch/load-forecast', date ? { date } : undefined)
}
