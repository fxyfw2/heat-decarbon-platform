import service, { http } from '@/api/request'
import type { DeviceOption } from '@/types/device'
import type {
  EnergyByDeviceFilter,
  EnergyByDeviceMatrix,
  EnergyByDeviceQuery
} from '@/types/energyByDevice'

/**
 * 分页查询能耗数据宽表。
 */
export function getEnergyByDevicePage(
  params: EnergyByDeviceQuery
): Promise<EnergyByDeviceMatrix> {
  return http.get<EnergyByDeviceMatrix>('/analysis/energy-by-device', { ...params })
}

/**
 * 查询配置了电量测点的设备选项。
 */
export function getEnergyByDeviceOptions(): Promise<DeviceOption[]> {
  return http.get<DeviceOption[]>('/analysis/energy-by-device/devices')
}

/**
 * 导出 Excel：走数据分析统一导出入口，返回二进制流由页面触发下载。
 */
export async function exportEnergyByDevice(data: EnergyByDeviceFilter): Promise<Blob> {
  const response = await service.post<Blob>('/analysis/export', {
    type: 'ENERGY_BY_DEVICE',
    ...data
  }, {
    responseType: 'blob'
  })
  return response.data
}
