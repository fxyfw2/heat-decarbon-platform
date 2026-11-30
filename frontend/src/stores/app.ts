import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { WS_URL } from '@/config'
import { getToken } from '@/utils/auth'
import { RealtimeClient, type RealtimeStatus } from '@/utils/websocket'
import {
  REALTIME_TYPE_MODE_STATE,
  type AdjustModeCode,
  type ModeStatePayload,
  type RealtimeMessage,
  type RunModeCode
} from '@/types/realtime'

/**
 * 应用级状态：实时通道连接、运行模式与调节模式。
 * <p>模式名称由服务端随消息下发，前端只保留编码，避免中英文案两处维护。</p>
 */
export const useAppStore = defineStore('app', () => {
  const runMode = ref<RunModeCode>('AUTO')
  const adjustMode = ref<AdjustModeCode>('ECONOMY')
  const runModeLabelFromServer = ref('')
  const adjustModeLabelFromServer = ref('')
  const updatedAt = ref('')
  const realtimeStatus = ref<RealtimeStatus>('idle')

  let client: RealtimeClient | null = null

  const runModeLabel = computed(() => runModeLabelFromServer.value || runMode.value)
  const adjustModeLabel = computed(() => adjustModeLabelFromServer.value || adjustMode.value)
  const realtimeConnected = computed(() => realtimeStatus.value === 'connected')

  function connectRealtime(): void {
    if (client) {
      return
    }
    client = new RealtimeClient({
      url: WS_URL,
      getToken,
      onStatusChange: (status) => {
        realtimeStatus.value = status
      },
      onMessage: handleRealtimeMessage
    })
    client.connect()
  }

  function disconnectRealtime(): void {
    client?.close()
    client = null
    realtimeStatus.value = 'idle'
  }

  /**
   * 应用一份模式状态快照。
   * <p>实时推送与页面首次加载、模式切换接口共用，避免三处各写一遍字段赋值。
   * 时间戳只有实时推送携带，接口响应不覆盖已有更新时间。</p>
   */
  function applyModeState(payload: ModeStatePayload, timestamp?: string): void {
    runMode.value = payload.runMode
    adjustMode.value = payload.adjustMode
    runModeLabelFromServer.value = typeof payload.runModeLabel === 'string' ? payload.runModeLabel : ''
    adjustModeLabelFromServer.value = typeof payload.adjustModeLabel === 'string' ? payload.adjustModeLabel : ''
    if (timestamp) {
      updatedAt.value = timestamp
    }
  }

  function handleRealtimeMessage(message: RealtimeMessage<unknown>): void {
    if (message.type !== REALTIME_TYPE_MODE_STATE) {
      return
    }
    const payload = message.data as Partial<ModeStatePayload> | null
    if (!payload || typeof payload.runMode !== 'string' || typeof payload.adjustMode !== 'string') {
      return
    }
    applyModeState(payload as ModeStatePayload, message.timestamp)
  }

  return {
    runMode,
    adjustMode,
    updatedAt,
    realtimeStatus,
    runModeLabel,
    adjustModeLabel,
    realtimeConnected,
    connectRealtime,
    disconnectRealtime,
    applyModeState
  }
})
