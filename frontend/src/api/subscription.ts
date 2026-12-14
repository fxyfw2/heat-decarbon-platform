import { http } from '@/api/request'
import type {
  SendLogPage,
  SendLogQuery,
  SendLogRecord,
  SendResult,
  SubscriptionPayload,
  SubscriptionRecord
} from '@/types/subscription'

/** 全部订阅，含接收人与最近发送结果。 */
export function listSubscriptions(): Promise<SubscriptionRecord[]> {
  return http.get<SubscriptionRecord[]>('/subscription')
}

/** 新建订阅。 */
export function createSubscription(payload: SubscriptionPayload): Promise<SubscriptionRecord> {
  return http.post<SubscriptionRecord>('/subscription', payload)
}

/** 编辑订阅，接收人整份替换。 */
export function updateSubscription(
  id: number,
  payload: SubscriptionPayload
): Promise<SubscriptionRecord> {
  return http.put<SubscriptionRecord>(`/subscription/${id}`, payload)
}

/** 删除订阅，历史发送日志保留。 */
export function deleteSubscription(id: number): Promise<void> {
  return http.delete<void>(`/subscription/${id}`)
}

/** 启停订阅，保存后立即生效。 */
export function toggleSubscription(id: number, enabled: boolean): Promise<SubscriptionRecord> {
  return http.post<SubscriptionRecord>(`/subscription/${id}/toggle`, { enabled })
}

/** 立即发送一次，用于验证配置；重试与 SMTP 超时可能超过默认 15 秒，单独放宽请求超时。 */
export function sendSubscriptionNow(id: number): Promise<SendResult> {
  return http.post<SendResult>(`/subscription/${id}/send`, undefined, { timeout: 60000 })
}

/** 发送日志分页，支持状态筛选。 */
export function getSendLogs(query: SendLogQuery): Promise<SendLogPage> {
  return http.get<SendLogPage>('/subscription/send-logs', {
    pageNum: query.pageNum,
    pageSize: query.pageSize,
    status: query.status || undefined
  })
}

/** 站内提醒：最近订阅发送的最终失败记录。 */
export function getSendReminders(): Promise<SendLogRecord[]> {
  return http.get<SendLogRecord[]>('/subscription/reminders')
}
