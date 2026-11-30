import { http } from '@/api/request'
import type { SettlementPreview } from '@/types/settlement'

/**
 * 按日期区间生成结算单预览；不传日期时后端默认取最新聚合日期往前 5 天。
 */
export function getSettlementPreview(
  startDate?: string,
  endDate?: string
): Promise<SettlementPreview> {
  return http.get<SettlementPreview>('/settlement/preview', { startDate, endDate })
}
