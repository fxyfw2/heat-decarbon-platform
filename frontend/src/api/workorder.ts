import { http } from '@/api/request'
import type { DeviceOption } from '@/types/device'
import type {
  WorkOrderAttachmentRecord,
  WorkOrderBoardQuery,
  WorkOrderCreatePayload,
  WorkOrderDetail,
  WorkOrderFlowPayload,
  WorkOrderRecord,
  WorkOrderStats
} from '@/types/workorder'

/**
 * 看板工单：按来源筛选返回全部工单，前端按状态分列。
 */
export function getWorkOrderBoard(params: WorkOrderBoardQuery = {}): Promise<WorkOrderRecord[]> {
  return http.get<WorkOrderRecord[]>('/workorder/kanban', { ...params })
}

/**
 * 四项统计：本月工单数、闭环率、平均处理时长与未闭环超时数。
 */
export function getWorkOrderStats(): Promise<WorkOrderStats> {
  return http.get<WorkOrderStats>('/workorder/stats')
}

/**
 * 手动建单可选的设备下拉。
 */
export function getWorkOrderDevices(): Promise<DeviceOption[]> {
  return http.get<DeviceOption[]>('/workorder/devices')
}

/**
 * 手动建单：服务端固定来源为手动、初始状态为待接单。
 */
export function createWorkOrder(data: WorkOrderCreatePayload): Promise<WorkOrderRecord> {
  return http.post<WorkOrderRecord>('/workorder', data)
}

/**
 * 工单详情：含流转时间线与附件列表。
 */
export function getWorkOrderDetail(id: number): Promise<WorkOrderDetail> {
  return http.get<WorkOrderDetail>(`/workorder/${id}`)
}

/**
 * 接单：待接单 → 处理中。
 */
export function acceptWorkOrder(id: number, data: WorkOrderFlowPayload = {}): Promise<WorkOrderDetail> {
  return http.post<WorkOrderDetail>(`/workorder/${id}/accept`, data)
}

/**
 * 开始处理：处理中状态记录实际开工时间，不改变状态。
 */
export function startWorkOrderProcessing(
  id: number,
  data: WorkOrderFlowPayload = {}
): Promise<WorkOrderDetail> {
  return http.post<WorkOrderDetail>(`/workorder/${id}/process`, data)
}

/**
 * 提交验收：处理中 → 待验收。
 */
export function submitWorkOrder(id: number, data: WorkOrderFlowPayload = {}): Promise<WorkOrderDetail> {
  return http.post<WorkOrderDetail>(`/workorder/${id}/submit`, data)
}

/**
 * 验收闭环：待验收 → 已闭环，回填处理耗时。
 */
export function closeWorkOrder(id: number, data: WorkOrderFlowPayload = {}): Promise<WorkOrderDetail> {
  return http.post<WorkOrderDetail>(`/workorder/${id}/close`, data)
}

/**
 * 验收退回：待验收 → 处理中，退回原因必填。
 */
export function rejectWorkOrder(id: number, data: WorkOrderFlowPayload): Promise<WorkOrderDetail> {
  return http.post<WorkOrderDetail>(`/workorder/${id}/reject`, data)
}

/**
 * 上传附件：类型与大小由服务端白名单校验。
 */
export function uploadWorkOrderAttachment(
  id: number,
  file: File
): Promise<WorkOrderAttachmentRecord> {
  const formData = new FormData()
  formData.append('file', file)
  return http.post<WorkOrderAttachmentRecord>(`/workorder/${id}/attachments`, formData, {
    timeout: 60000
  })
}

/**
 * 预览附件：返回二进制，前端按图片或 PDF 渲染。
 */
export function getWorkOrderAttachmentBlob(
  orderId: number,
  attachmentId: number
): Promise<Blob> {
  return http.getBlob(`/workorder/${orderId}/attachments/${attachmentId}/preview`, {
    timeout: 60000
  })
}

/**
 * 删除附件：逻辑删除元数据并清理物理文件。
 */
export function deleteWorkOrderAttachment(orderId: number, attachmentId: number): Promise<void> {
  return http.delete<void>(`/workorder/${orderId}/attachments/${attachmentId}`)
}
