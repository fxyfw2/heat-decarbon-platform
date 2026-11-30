import { http } from '@/api/request'
import type { SceneSnapshot } from '@/types/scene'

/**
 * 查询 3D 组态快照，作为实时通道未连接时的首屏数据。
 */
export function getScene(): Promise<SceneSnapshot> {
  return http.get<SceneSnapshot>('/monitor/scene')
}
