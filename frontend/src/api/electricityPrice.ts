import { http } from '@/api/request'
import type { PageResult } from '@/types/api'
import type { ElectricityPrice, ElectricityPricePayload } from '@/types/electricityPrice'

export interface ElectricityPriceQuery {
  month: string
  pageNum: number
  pageSize: number
}

/**
 * 按月分页查询电价方案。
 */
export function getElectricityPricePage(params: ElectricityPriceQuery): Promise<PageResult<ElectricityPrice>> {
  return http.get<PageResult<ElectricityPrice>>('/config/electricity-price', { ...params })
}

export function createElectricityPrice(data: ElectricityPricePayload): Promise<ElectricityPrice> {
  return http.post<ElectricityPrice>('/config/electricity-price', data)
}

export function updateElectricityPrice(id: number, data: ElectricityPricePayload): Promise<ElectricityPrice> {
  return http.put<ElectricityPrice>(`/config/electricity-price/${id}`, data)
}

export function deleteElectricityPrice(id: number): Promise<void> {
  return http.delete<void>(`/config/electricity-price/${id}`)
}
