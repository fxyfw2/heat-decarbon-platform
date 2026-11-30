import type { TimeGranularity } from './analysis'

/**
 * 分时能耗列表行，与后端 TimeSharingEnergyVO 对应。
 */
export interface TimeSharingEnergy {
  time: string
  totalEnergy: number
  sharpEnergy: number
  peakEnergy: number
  flatEnergy: number
  valleyEnergy: number
  deepValleyEnergy: number
  unit: string
}

/**
 * 分时能耗查询条件；deviceId 为空表示系统总表。
 */
export interface TimeSharingEnergyFilter {
  deviceId?: number
  granularity: TimeGranularity
  startDate: string
  endDate: string
}

/**
 * 分页查询条件。
 */
export interface TimeSharingEnergyQuery extends TimeSharingEnergyFilter {
  pageNum: number
  pageSize: number
}
