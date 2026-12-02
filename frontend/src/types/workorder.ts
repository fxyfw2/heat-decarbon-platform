/**
 * 工单状态、来源、优先级与流转动作编码，与后端枚举及 ops_work_order 字段一致。
 */
export type WorkOrderStatusCode = 'PENDING' | 'PROCESSING' | 'PENDING_ACCEPTANCE' | 'CLOSED'

export type WorkOrderSourceCode = 'MANUAL' | 'HEALTH_WARNING' | 'ALARM_CONVERT'

export type WorkOrderPriorityCode = 'HIGH' | 'NORMAL' | 'LOW'

export type WorkOrderFlowActionCode =
  | 'CREATE'
  | 'ACCEPT'
  | 'PROCESS'
  | 'SUBMIT'
  | 'CLOSE'
  | 'REJECT'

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
 * 工单流转记录，与后端 WorkOrderFlowVO 对应。
 */
export interface WorkOrderFlowRecord {
  id: number
  action: WorkOrderFlowActionCode
  actionLabel: string
  fromStatus: WorkOrderStatusCode | null
  fromStatusLabel: string
  toStatus: WorkOrderStatusCode
  toStatusLabel: string
  operatorName: string | null
  operateTime: string
  remark: string | null
}

/**
 * 工单附件元数据，与后端 WorkOrderAttachmentVO 对应；文件内容走预览接口。
 */
export interface WorkOrderAttachmentRecord {
  id: number
  fileName: string
  fileSize: number
  fileType: string | null
  uploadTime: string
}

/**
 * 工单详情，与后端 WorkOrderDetailVO 对应。
 */
export interface WorkOrderDetail extends WorkOrderRecord {
  flows: WorkOrderFlowRecord[]
  attachments: WorkOrderAttachmentRecord[]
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

/**
 * 流转备注：接单与开始处理可省略，提交验收与闭环选填，退回必填。
 */
export interface WorkOrderFlowPayload {
  remark?: string
}
