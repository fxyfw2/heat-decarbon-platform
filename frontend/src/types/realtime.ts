/**
 * 运行模式编码，与后端 RunMode 枚举一致。
 */
export type RunModeCode = 'AI' | 'AUTO' | 'MANUAL'

/**
 * 调节模式编码，与后端 AdjustMode 枚举一致。
 */
export type AdjustModeCode = 'ECONOMY' | 'CARBON'

/**
 * 运行模式状态消息类型，与后端 RealtimeMessage.TYPE_MODE_STATE 一致。
 */
export const REALTIME_TYPE_MODE_STATE = 'MODE_STATE'

/**
 * 3D 组态遥测消息类型，与后端 RealtimeMessage.TYPE_DEVICE_TELEMETRY 一致。
 */
export const REALTIME_TYPE_DEVICE_TELEMETRY = 'DEVICE_TELEMETRY'

/**
 * 实时通道消息信封，与后端 RealtimeMessage 对应。
 */
export interface RealtimeMessage<T> {
  type: string
  timestamp: string
  data: T | null
}

/**
 * 运行模式状态负载，与后端 ModeStateVO 对应；名称直接取服务端下发值。
 */
export interface ModeStatePayload {
  runMode: RunModeCode
  runModeLabel?: string
  adjustMode: AdjustModeCode
  adjustModeLabel?: string
}
