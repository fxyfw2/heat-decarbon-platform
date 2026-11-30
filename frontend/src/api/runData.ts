import service, { http } from '@/api/request'
import type { PageResult } from '@/types/api'
import type { RunData, RunDataFilter, RunDataQuery } from '@/types/runData'

/**
 * 分页查询运行数据。
 */
export function getRunDataPage(params: RunDataQuery): Promise<PageResult<RunData>> {
  return http.get<PageResult<RunData>>('/analysis/run-data', { ...params })
}

/**
 * 导出 Excel：走数据分析统一导出入口，返回二进制流由页面触发下载。
 */
export async function exportRunData(data: RunDataFilter): Promise<Blob> {
  const response = await service.post<Blob>('/analysis/export', {
    type: 'RUN_DATA',
    ...data
  }, {
    responseType: 'blob'
  })
  return response.data
}
