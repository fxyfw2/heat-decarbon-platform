import type { PageResult } from '@/types/api'

/** 报表模板编码，与后端 SubscriptionTemplate 一致。 */
export type SubscriptionTemplateCode =
  | 'OVERVIEW'
  | 'STEAM'
  | 'EFFICIENCY'
  | 'ENERGY_SHARING'
  | 'CARBON'
  | 'HEALTH'

/** 发送周期编码，与后端 SubscriptionPeriod 一致。 */
export type SubscriptionPeriodCode = 'DAILY' | 'WEEKLY' | 'MONTHLY' | 'CRON'

/** 报表格式编码。 */
export type SubscriptionFormatCode = 'PDF' | 'EXCEL'

/** 发送状态。 */
export type SendStatus = 'SUCCESS' | 'FAIL'

/** 订阅列表行，与 SubscriptionVO 对应。 */
export interface SubscriptionRecord {
  id: number
  subscriptionName: string
  templateCode: SubscriptionTemplateCode
  templateLabel: string
  periodType: SubscriptionPeriodCode
  /** 周期文案，例如“每日 08:00” */
  periodLabel: string
  cronExpr: string | null
  /** HH:mm */
  sendTime: string | null
  format: SubscriptionFormatCode
  formatLabel: string
  enabled: boolean
  lastSendTime: string | null
  lastSendStatus: SendStatus | null
  lastSendStatusLabel: string
  remark: string | null
  receiverCount: number
  receivers: string[]
}

/** 新建与编辑订阅的请求体。 */
export interface SubscriptionPayload {
  subscriptionName: string
  templateCode: SubscriptionTemplateCode
  periodType: SubscriptionPeriodCode
  cronExpr: string | null
  sendTime: string | null
  format: SubscriptionFormatCode
  enabled: boolean
  receivers: string[]
  remark: string | null
}

/** 发送日志行，与 SendLogVO 对应。 */
export interface SendLogRecord {
  id: number
  subscriptionId: number | null
  subscriptionName: string
  channel: string
  sendTime: string
  status: SendStatus
  statusLabel: string
  receiverCount: number
  detail: string | null
  retryCount: number
  failReason: string | null
}

/** 发送日志查询条件。 */
export interface SendLogQuery {
  pageNum: number
  pageSize: number
  status: SendStatus | ''
}

export type SendLogPage = PageResult<SendLogRecord>

/** 立即发送结果，与 SendResultVO 对应。 */
export interface SendResult {
  subscriptionId: number
  subscriptionName: string
  success: boolean
  receiverCount: number
  retryCount: number
  sendTime: string
  failReason: string | null
  receivers: string[]
}
