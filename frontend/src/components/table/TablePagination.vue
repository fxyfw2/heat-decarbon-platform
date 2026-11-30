<template>
  <div class="table-pagination">
    <span class="table-pagination__total">共 {{ total }} 条数据</span>
    <el-pagination
      :current-page="pageNum"
      :page-size="pageSize"
      :page-sizes="pageSizes"
      :total="total"
      layout="sizes, prev, pager, next, jumper"
      background
      @change="handleChange"
    />
  </div>
</template>

<script setup lang="ts">
/**
 * 列表分页条：统一“共 N 条数据 + 每页条数 + 翻页”的查询页页脚形态。
 * 页码与每页条数通过 v-model 回写，变更后触发 change 供页面重新取数。
 */
const props = withDefaults(defineProps<{
  total: number
  pageNum: number
  pageSize: number
  pageSizes?: number[]
}>(), {
  pageSizes: () => [10, 20, 50, 100]
})

const emit = defineEmits<{
  'update:pageNum': [value: number]
  'update:pageSize': [value: number]
  change: []
}>()

function handleChange(currentPage: number, size: number): void {
  // 每页条数变化时回到第一页，避免页码越界
  const nextPage = size === props.pageSize ? currentPage : 1
  emit('update:pageNum', nextPage)
  emit('update:pageSize', size)
  emit('change')
}
</script>

<style scoped>
.table-pagination {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding-top: 18px;
}

.table-pagination__total {
  font-size: 13px;
  color: var(--td-color-text-secondary);
}
</style>
