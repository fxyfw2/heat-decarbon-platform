<template>
  <section class="run-data">
    <header class="run-data__head">
      <h1 class="run-data__title">运行数据</h1>
    </header>

    <div class="run-data__filter">
      <el-radio-group
        :model-value="query.granularity"
        class="run-data__granularity"
        @change="handleGranularityChange"
      >
        <el-radio-button value="HOUR">时</el-radio-button>
        <el-radio-button value="DAY">日</el-radio-button>
        <el-radio-button value="MONTH">月</el-radio-button>
      </el-radio-group>

      <el-date-picker
        :model-value="dateRange"
        type="daterange"
        value-format="YYYY-MM-DD"
        range-separator="-"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        :clearable="false"
        class="run-data__date"
        @change="handleDateChange"
      />

      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
      <el-button
        v-if="canExport"
        :icon="Download"
        :loading="exporting"
        @click="handleExport"
      >
        导出
      </el-button>
    </div>

    <el-table
      v-loading="loading"
      :data="records"
      :header-cell-style="headerCellStyle"
      empty-text="暂无数据"
      class="run-data__table"
    >
      <el-table-column prop="time" label="时间" align="center" min-width="180" />
      <el-table-column label="热泵供应热量（GJ）" align="center" min-width="180">
        <template #default="{ row }">{{ formatMetric(row.heatSupplyGj) }}</template>
      </el-table-column>
      <el-table-column label="G区工艺用汽/蒸汽流量（kg）" align="center" min-width="220">
        <template #default="{ row }">{{ formatMetric(row.gAreaFlowKg) }}</template>
      </el-table-column>
      <el-table-column label="H区工艺用汽/蒸汽流量（kg）" align="center" min-width="220">
        <template #default="{ row }">{{ formatMetric(row.hAreaFlowKg) }}</template>
      </el-table-column>
      <el-table-column label="电极蒸汽锅炉蒸汽/蒸汽流量（kg）" align="center" min-width="240">
        <template #default="{ row }">{{ formatMetric(row.boilerFlowKg) }}</template>
      </el-table-column>
      <el-table-column label="末端蒸汽流量计（kg）" align="center" min-width="200">
        <template #default="{ row }">{{ formatMetric(row.terminalFlowKg) }}</template>
      </el-table-column>
    </el-table>

    <TablePagination
      v-model:page-num="query.pageNum"
      v-model:page-size="query.pageSize"
      :total="total"
      @change="load"
    />
  </section>
</template>

<script setup lang="ts">
/**
 * 运行数据页：按时间粒度查询热泵供应热量与 G/H 区、电锅炉、末端蒸汽流量。
 * 时/日/月分别为区间值、当日累计与当月累计；筛选条件变化后回到第一页重新取数。
 */
import { computed, onMounted, reactive, ref } from 'vue'
import { Download, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import TablePagination from '@/components/table/TablePagination.vue'
import { exportRunData, getRunDataPage } from '@/api/runData'
import { usePagedQuery } from '@/composables/usePagedQuery'
import { useUserStore } from '@/stores/user'
import type { TimeGranularity } from '@/types/analysis'
import { defaultAnalysisDateRange, formatMetric, validateAnalysisRange } from '@/utils/analysis'
import { downloadBlob } from '@/utils/download'

const userStore = useUserStore()
const canExport = computed(() => userStore.hasPermission('analysis:export'))

const initialRange = defaultAnalysisDateRange()
const query = reactive({
  granularity: 'DAY' as TimeGranularity,
  startDate: initialRange[0],
  endDate: initialRange[1],
  pageNum: 1,
  pageSize: 10
})
const dateRange = ref<[string, string]>(initialRange)
const exporting = ref(false)

const headerCellStyle = {
  background: 'var(--td-color-border-light)',
  color: 'var(--td-color-text)',
  fontWeight: '600'
}

const { records, total, loading, load, search } = usePagedQuery(query, (params) =>
  getRunDataPage({
    granularity: params.granularity,
    startDate: params.startDate,
    endDate: params.endDate,
    pageNum: params.pageNum,
    pageSize: params.pageSize
  })
)

function handleSearch(): void {
  const message = validateAnalysisRange(query)
  if (message) {
    ElMessage.warning(message)
    return
  }
  void search()
}

function handleGranularityChange(value: string | number | boolean): void {
  const previous = query.granularity
  query.granularity = value as TimeGranularity
  const message = validateAnalysisRange(query)
  if (message) {
    query.granularity = previous
    ElMessage.warning(message)
    return
  }
  void search()
}

function handleDateChange(value: unknown): void {
  if (!Array.isArray(value) || value.length !== 2) {
    return
  }
  const startDate = String(value[0])
  const endDate = String(value[1])
  const message = validateAnalysisRange({ granularity: query.granularity, startDate, endDate })
  if (message) {
    dateRange.value = [query.startDate, query.endDate]
    ElMessage.warning(message)
    return
  }
  query.startDate = startDate
  query.endDate = endDate
  void search()
}

function handleReset(): void {
  const range = defaultAnalysisDateRange()
  query.granularity = 'DAY'
  query.startDate = range[0]
  query.endDate = range[1]
  query.pageSize = 10
  dateRange.value = range
  void search()
}

async function handleExport(): Promise<void> {
  const message = validateAnalysisRange(query)
  if (message) {
    ElMessage.warning(message)
    return
  }

  exporting.value = true
  try {
    const blob = await exportRunData({
      granularity: query.granularity,
      startDate: query.startDate,
      endDate: query.endDate
    })
    downloadBlob(blob, `运行数据_${query.startDate.replace(/-/g, '')}_${query.endDate.replace(/-/g, '')}.xlsx`)
  } catch {
    // 请求拦截器已提示失败原因，保留当前筛选条件供用户调整
  } finally {
    exporting.value = false
  }
}

onMounted(() => {
  void load()
})
</script>

<style scoped>
.run-data {
  min-height: calc(100vh - 108px);
  padding: 20px 24px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.run-data__head {
  padding-bottom: 16px;
  border-bottom: 1px solid var(--td-color-border-light);
}

.run-data__title {
  font-size: 20px;
  font-weight: 650;
  letter-spacing: 0.01em;
  color: var(--td-color-text);
}

.run-data__filter {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  margin: 18px 0 16px;
}

.run-data__date {
  width: 280px;
}

.run-data__granularity :deep(.el-radio-button__inner) {
  padding: 8px 18px;
}

.run-data__table {
  width: 100%;
}
</style>
