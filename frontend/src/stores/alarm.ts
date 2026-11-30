import { ref } from 'vue'
import { defineStore } from 'pinia'
import { getUnprocessedAlarmCount } from '@/api/alarm'

/**
 * 告警摘要：顶部铃铛只消费未处理数，明细由告警记录页按需查询。
 * <p>计数接口异常时保持 0，不向用户弹错误提示，避免导航框架被后端抖动干扰。</p>
 */
export const useAlarmStore = defineStore('alarm', () => {
  const unprocessedCount = ref(0)
  const loading = ref(false)

  async function refreshUnprocessedCount(): Promise<void> {
    if (loading.value) {
      return
    }
    loading.value = true
    try {
      const result = await getUnprocessedAlarmCount()
      const count = Number(result.count)
      unprocessedCount.value = Number.isFinite(count) ? Math.max(0, Math.trunc(count)) : 0
    } catch {
      unprocessedCount.value = 0
    } finally {
      loading.value = false
    }
  }

  function reset(): void {
    unprocessedCount.value = 0
  }

  return {
    unprocessedCount,
    loading,
    refreshUnprocessedCount,
    reset
  }
})
