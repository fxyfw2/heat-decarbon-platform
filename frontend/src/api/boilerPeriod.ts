import { http } from '@/api/request'
import type { BoilerPeriod, BoilerPeriodPayloadItem } from '@/types/boilerPeriod'

/**
 * 查询当前生效的电锅炉运行时段，按配置顺序返回。
 */
export function getBoilerPeriods(): Promise<BoilerPeriod[]> {
  return http.get<BoilerPeriod[]>('/config/boiler-period')
}

/**
 * 整份替换保存电锅炉运行时段。
 */
export function saveBoilerPeriods(periods: BoilerPeriodPayloadItem[]): Promise<BoilerPeriod[]> {
  return http.post<BoilerPeriod[]>('/config/boiler-period', { periods })
}
