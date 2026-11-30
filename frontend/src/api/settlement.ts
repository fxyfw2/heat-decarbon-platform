import { http } from '@/api/request'
import type { PageResult } from '@/types/api'
import type {
  SettlementDocument,
  SettlementListQuery,
  SettlementListItem,
  SettlementPreview,
  SettlementSendResult
} from '@/types/settlement'

/**
 * 按日期区间生成结算单预览；不传日期时后端默认取最新聚合日期往前 5 天。
 */
export function getSettlementPreview(
  startDate?: string,
  endDate?: string
): Promise<SettlementPreview> {
  return http.get<SettlementPreview>('/settlement/preview', { startDate, endDate })
}

/**
 * 按自然月生成正式结算单；同月重复提交由后端返回已有单据。
 */
export function generateSettlement(month: string): Promise<SettlementDocument> {
  return http.post<SettlementDocument>('/settlement/generate', undefined, { params: { month } })
}

/**
 * 分页查询历史正式单据，可按月份过滤。
 */
export function getSettlementList(query: SettlementListQuery): Promise<PageResult<SettlementListItem>> {
  return http.get<PageResult<SettlementListItem>>('/settlement/list', { ...query })
}

/**
 * 读取正式单据详情；版面来自生成时固化的快照。
 */
export function getSettlementDetail(id: number): Promise<SettlementDocument> {
  return http.get<SettlementDocument>(`/settlement/${id}`)
}

/**
 * 按参数表配置的收件人发送结算单邮件。
 */
export function sendSettlementEmail(id: number): Promise<SettlementSendResult> {
  return http.post<SettlementSendResult>(`/settlement/${id}/send-email`)
}
