import service, { http } from '@/api/request'
import type { PageResult } from '@/types/api'
import type { DeviceOption } from '@/types/device'
import type {
  TimeSharingEnergy,
  TimeSharingEnergyFilter,
  TimeSharingEnergyQuery
} from '@/types/timeSharingEnergy'

/**
 * 分页查询分时能耗。
 */
export function getTimeSharingEnergyPage(
  params: TimeSharingEnergyQuery
): Promise<PageResult<TimeSharingEnergy>> {
  return http.get<PageResult<TimeSharingEnergy>>('/analysis/time-sharing-energy', { ...params })
}

/**
 * 查询配置了电量测点的设备选项。
 */
export function getEnergyDeviceOptions(): Promise<DeviceOption[]> {
  return http.get<DeviceOption[]>('/analysis/time-sharing-energy/devices')
}

/**
 * 导出 Excel：走数据分析统一导出入口，返回二进制流由页面触发下载。
 */
export async function exportTimeSharingEnergy(data: TimeSharingEnergyFilter): Promise<Blob> {
  const response = await service.post<Blob>('/analysis/export', {
    type: 'TIME_SHARING',
    ...data
  }, {
    responseType: 'blob'
  })
  return response.data
}
