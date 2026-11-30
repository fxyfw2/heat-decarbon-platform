import { ref, shallowRef } from 'vue'
import type { PageResult } from '@/types/api'

export interface PageQuery {
  pageNum: number
  pageSize: number
}

/**
 * 查询页取数编排：统一加载态、分页数据、末页回退与查询/重置语义。
 * 页面只需维护筛选条件对象与具体接口调用，避免每页重复实现取数流程。
 */
export function usePagedQuery<T, Q extends PageQuery>(
  query: Q,
  fetcher: (query: Q) => Promise<PageResult<T>>
) {
  const records = shallowRef<T[]>([])
  const total = ref(0)
  const loading = ref(false)

  async function load(): Promise<void> {
    loading.value = true
    try {
      const result = await fetcher(query)
      records.value = result.records
      total.value = result.total
      // 删除末页最后一条后自动回退一页，避免出现“总数大于 0 但当前页为空”
      if (result.records.length === 0 && result.total > 0 && query.pageNum > 1) {
        query.pageNum -= 1
        await load()
      }
    } catch {
      records.value = []
      total.value = 0
    } finally {
      loading.value = false
    }
  }

  async function search(): Promise<void> {
    query.pageNum = 1
    await load()
  }

  return { records, total, loading, load, search }
}
