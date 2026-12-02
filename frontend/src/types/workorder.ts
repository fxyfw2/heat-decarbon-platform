/**
 * 工单状态、来源与优先级编码，与后端枚举及 ops_work_order 字段一致。
 */
export type WorkOrderStatusCode = 'PENDING' | 'PROCESSING' | 'PENDING_ACCEPTANCE' | 'CLOSED'

export type WorkOrderSourceCode = 'MANUAL' | 'HEALTH_WARNING' | 'ALARM_CONVERT'

export type WorkOrderPriorityCode = 'HIGH' | 'NORMAL' | 'LOW'

/**
 * 看板工单卡片，与后端 WorkOrderVO 对应。
 */
export interface WorkOrderRecord {
  id: number
  orderNo: string
  deviceId: number | null
  deviceName: string
  title: string
  description: string | null
  source: WorkOrderSourceCode
  sourceLabel: string
  status: WorkOrderStatusCode
  statusLabel: string
  priority: WorkOrderPriorityCode
  priorityLabel: string
  assignee: string | null
  creatorName: string | null
  deadline: string | null
  acceptTime: string | null
  finishTime: string | null
  closeTime: string | null
  costHours: number | null
  overdue: boolean
  createTime: string
}

/**
 * 四项统计，与后端 WorkOrderStatsVO 对应。
 */
export interface WorkOrderStats {
  statMonth: string
  monthTotal: number
  closedRate: number
  avgCostHours: number | null
  overdueCount: number
}

/**
 * 看板查询条件：来源为空表示全部。
 */
export interface WorkOrderBoardQuery {
  source?: WorkOrderSourceCode
}

/**
 * 手动建单请求；来源由服务端固定为 MANUAL。
 */
export interface WorkOrderCreatePayload {
  deviceId: number
  title: string
  description: string
  assignee: string
  priority: WorkOrderPriorityCode
  deadline?: string
}
