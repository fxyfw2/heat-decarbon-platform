import type { RealtimeMessage } from '@/types/realtime'

export type RealtimeStatus = 'idle' | 'connecting' | 'connected' | 'disconnected'

interface RealtimeClientOptions {
  url: string
  /** 每次建立连接时读取当前令牌，避免重连时使用过期令牌。 */
  getToken: () => string
  onMessage: (message: RealtimeMessage<unknown>) => void
  onStatusChange: (status: RealtimeStatus) => void
}

const RECONNECT_DELAYS = [1000, 2000, 4000, 8000, 15000]

const WATCHDOG_INTERVAL_MS = 5000

/** 超过该时长未收到任何消息即判定连接假死，主动断开触发重连。 */
const STALE_TIMEOUT_MS = 20000

/**
 * 实时通道客户端：负责连接、断线重连与假死检测。
 * <p>服务端每 5 秒推送运行模式状态与 3D 组态遥测，消息本身就是心跳；看门狗在连续 20 秒无消息时重连。</p>
 */
export class RealtimeClient {
  private socket: WebSocket | null = null

  private reconnectTimer: number | null = null

  private watchdogTimer: number | null = null

  private attempt = 0

  private lastMessageAt = 0

  private closedByUser = false

  constructor(private readonly options: RealtimeClientOptions) {}

  connect(): void {
    if (this.socket && (this.socket.readyState === WebSocket.OPEN
      || this.socket.readyState === WebSocket.CONNECTING)) {
      return
    }
    const token = this.options.getToken()
    if (!token) {
      this.options.onStatusChange('idle')
      return
    }
    this.closedByUser = false
    this.clearReconnectTimer()
    this.options.onStatusChange('connecting')

    const socket = new WebSocket(`${this.options.url}?token=${encodeURIComponent(token)}`)
    this.socket = socket

    socket.onopen = () => {
      this.attempt = 0
      this.lastMessageAt = Date.now()
      this.options.onStatusChange('connected')
      this.startWatchdog()
    }

    socket.onmessage = (event) => {
      this.lastMessageAt = Date.now()
      this.dispatch(event.data)
    }

    // 连接失败与握手拒绝都会走到 onclose，重连逻辑统一在此处理。
    socket.onclose = () => {
      this.stopWatchdog()
      if (this.socket === socket) {
        this.socket = null
      }
      if (this.closedByUser) {
        return
      }
      this.options.onStatusChange('disconnected')
      this.scheduleReconnect()
    }
  }

  close(): void {
    this.closedByUser = true
    this.clearReconnectTimer()
    this.stopWatchdog()
    const socket = this.socket
    this.socket = null
    socket?.close()
    this.options.onStatusChange('idle')
  }

  private dispatch(raw: unknown): void {
    if (typeof raw !== 'string') {
      return
    }
    try {
      const message = JSON.parse(raw) as RealtimeMessage<unknown>
      this.options.onMessage(message)
    } catch {
      // 非 JSON 帧直接忽略，避免单条脏数据中断连接
    }
  }

  private scheduleReconnect(): void {
    const delay = RECONNECT_DELAYS[Math.min(this.attempt, RECONNECT_DELAYS.length - 1)]
    this.attempt += 1
    this.reconnectTimer = window.setTimeout(() => this.connect(), delay)
  }

  private clearReconnectTimer(): void {
    if (this.reconnectTimer !== null) {
      window.clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
  }

  private startWatchdog(): void {
    this.stopWatchdog()
    this.watchdogTimer = window.setInterval(() => {
      if (Date.now() - this.lastMessageAt > STALE_TIMEOUT_MS) {
        this.socket?.close()
      }
    }, WATCHDOG_INTERVAL_MS)
  }

  private stopWatchdog(): void {
    if (this.watchdogTimer !== null) {
      window.clearInterval(this.watchdogTimer)
      this.watchdogTimer = null
    }
  }
}
