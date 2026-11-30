/**
 * 设备运行状态编码，与后端 dev_device.run_status 一致。
 */
export type RunStatusCode = 'RUNNING' | 'STOPPED' | 'MAINTENANCE'

/**
 * 场景测点最新值；未采集时 value / ts / quality 为空。
 */
export interface ScenePoint {
  code: string
  name: string
  type: string
  unit: string | null
  value: number | null
  ts: string | null
  quality: number | null
}

/**
 * 场景设备节点；位置由前端布局常量按设备编码匹配。
 */
export interface SceneDevice {
  id: number
  code: string
  name: string
  typeCode: string | null
  typeName: string | null
  areaCode: string | null
  location: string | null
  runStatus: RunStatusCode
  points: ScenePoint[]
}

/**
 * 3D 组态快照，接口首屏与实时通道共用同一结构。
 */
export interface SceneSnapshot {
  generatedAt: string
  devices: SceneDevice[]
}
