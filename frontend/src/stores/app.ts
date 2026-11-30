import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { WS_URL } from '@/config'
import { getToken } from '@/utils/auth'
import { RealtimeClient, type RealtimeStatus } from '@/utils/websocket'
import {
  REALTIME_TYPE_DEVICE_TELEMETRY,
  REALTIME_TYPE_MODE_STATE,
  type AdjustModeCode,
  type ModeStatePayload,
  type RealtimeMessage,
  type RunModeCode
} from '@/types/realtime'
import type { SceneSnapshot } from '@/types/scene'

/**
 * 应用级状态：实时通道连接、运行模式与调节模式、3D 组态遥测快照。
 * <p>模式名称由服务端随消息下发，前端只保留编码，避免中英文案两处维护；
 * 遥测快照在断线时保留最后一份，页面据此继续显示标注并提示降级。</p>
 */
export const useAppStore = defineStore('app', () => {
  const runMode = ref<RunModeCode>('AUTO')
  const adjustMode = ref<AdjustModeCode>('ECONOMY')
  const runModeLabelFromServer = ref('')
  const adjustModeLabelFromServer = ref('')
  const updatedAt = ref('')
  const sceneSnapshot = ref<SceneSnapshot | null>(null)
  const sceneUpdatedAt = ref('')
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
    sceneSnapshot.value = null
    sceneUpdatedAt.value = ''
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

  /**
   * 应用一份 3D 组态快照；实时通道与首屏接口共用。
   * <p>接口响应可能晚于实时推送到达，按生成时间戳只接受较新的快照，避免旧数据
   * 覆盖新数据；时间格式固定为 yyyy-MM-dd HH:mm:ss，可直接按字符串比较。</p>
   */
  function applySceneSnapshot(payload: SceneSnapshot, timestamp?: string): void {
    const generatedAt = payload.generatedAt || timestamp || ''
    if (sceneSnapshot.value && generatedAt && sceneUpdatedAt.value && generatedAt < sceneUpdatedAt.value) {
      return
    }
    sceneSnapshot.value = payload
    sceneUpdatedAt.value = generatedAt
  }

  function handleRealtimeMessage(message: RealtimeMessage<unknown>): void {
    if (message.type === REALTIME_TYPE_DEVICE_TELEMETRY) {
      const scene = message.data as Partial<SceneSnapshot> | null
      if (!scene || !Array.isArray(scene.devices)) {
        return
      }
      applySceneSnapshot(scene as SceneSnapshot, message.timestamp)
      return
    }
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
    sceneSnapshot,
    sceneUpdatedAt,
    realtimeStatus,
    runModeLabel,
    adjustModeLabel,
    realtimeConnected,
    connectRealtime,
    disconnectRealtime,
    applyModeState,
    applySceneSnapshot
  }
})
