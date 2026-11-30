<template>
  <section class="time-sharing">
    <header class="time-sharing__head">
      <h1 class="time-sharing__title">分时能耗</h1>
    </header>

    <div class="time-sharing__filter">
      <el-select
        :model-value="query.deviceId"
        placeholder="设备"
        class="time-sharing__device"
        @change="handleDeviceChange"
      >
        <el-option label="系统总表" :value="0" />
        <el-option
          v-for="item in deviceOptions"
          :key="item.id"
          :label="item.name"
          :value="item.id"
        />
      </el-select>

      <el-radio-group
        :model-value="query.granularity"
        class="time-sharing__granularity"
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
        class="time-sharing__date"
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
      class="time-sharing__table"
    >
      <el-table-column prop="time" label="时间" align="center" min-width="180" />
      <el-table-column label="总能耗" align="center" min-width="150">
        <template #default="{ row }">{{ formatMetric(row.totalEnergy) }}</template>
      </el-table-column>
      <el-table-column label="尖时能耗" align="center" min-width="150">
        <template #default="{ row }">{{ formatMetric(row.sharpEnergy) }}</template>
      </el-table-column>
      <el-table-column label="峰时能耗" align="center" min-width="150">
        <template #default="{ row }">{{ formatMetric(row.peakEnergy) }}</template>
      </el-table-column>
      <el-table-column label="平时能耗" align="center" min-width="150">
        <template #default="{ row }">{{ formatMetric(row.flatEnergy) }}</template>
      </el-table-column>
      <el-table-column label="谷时能耗" align="center" min-width="150">
        <template #default="{ row }">{{ formatMetric(row.valleyEnergy) }}</template>
      </el-table-column>
      <el-table-column label="深谷时能耗" align="center" min-width="150">
        <template #default="{ row }">{{ formatMetric(row.deepValleyEnergy) }}</template>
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
 * 分时能耗页：按设备与时间粒度查询尖/峰/平/谷/深谷电量。
 * 筛选条件变化后自动回到第一页重新取数；导出使用当前筛选条件，不受分页限制。
 */
import { computed, onMounted, reactive, ref } from 'vue'
import { Download, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import TablePagination from '@/components/table/TablePagination.vue'
import {
  exportTimeSharingEnergy,
  getEnergyDeviceOptions,
  getTimeSharingEnergyPage
} from '@/api/timeSharingEnergy'
import { usePagedQuery } from '@/composables/usePagedQuery'
import { useUserStore } from '@/stores/user'
import type { DeviceOption } from '@/types/device'
import type { TimeGranularity } from '@/types/analysis'
import { defaultAnalysisDateRange, formatMetric, validateAnalysisRange } from '@/utils/analysis'
import { downloadBlob } from '@/utils/download'

const userStore = useUserStore()
const canExport = computed(() => userStore.hasPermission('analysis:export'))

const initialRange = defaultAnalysisDateRange()
const query = reactive({
  deviceId: undefined as number | undefined,
  granularity: 'DAY' as TimeGranularity,
  startDate: initialRange[0],
  endDate: initialRange[1],
  pageNum: 1,
  pageSize: 10
})
const dateRange = ref<[string, string]>(initialRange)
const deviceOptions = ref<DeviceOption[]>([])
const exporting = ref(false)

const headerCellStyle = {
  background: 'var(--td-color-border-light)',
  color: 'var(--td-color-text)',
  fontWeight: '600'
}

const { records, total, loading, load, search } = usePagedQuery(query, (params) =>
  getTimeSharingEnergyPage({
    deviceId: params.deviceId,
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

function handleDeviceChange(value: number | string | undefined): void {
  query.deviceId = typeof value === 'number' ? value : undefined
  handleSearch()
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
  query.deviceId = undefined
  query.granularity = 'DAY'
  query.startDate = range[0]
  query.endDate = range[1]
  query.pageSize = 10
  dateRange.value = range
  void search()
}

async function loadDeviceOptions(): Promise<void> {
  try {
    deviceOptions.value = await getEnergyDeviceOptions()
  } catch {
    deviceOptions.value = []
  }
}

async function handleExport(): Promise<void> {
  const message = validateAnalysisRange(query)
  if (message) {
    ElMessage.warning(message)
    return
  }

  exporting.value = true
  try {
    const blob = await exportTimeSharingEnergy({
      deviceId: query.deviceId,
      granularity: query.granularity,
      startDate: query.startDate,
      endDate: query.endDate
    })
    downloadBlob(blob, `分时能耗_${query.startDate.replace(/-/g, '')}_${query.endDate.replace(/-/g, '')}.xlsx`)
  } catch {
    // 请求拦截器已提示失败原因，保留当前筛选条件供用户调整
  } finally {
    exporting.value = false
  }
}

onMounted(() => {
  void loadDeviceOptions()
  void load()
})
</script>

<style scoped>
.time-sharing {
  min-height: calc(100vh - 108px);
  padding: 20px 24px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.time-sharing__head {
  padding-bottom: 16px;
  border-bottom: 1px solid var(--td-color-border-light);
}

.time-sharing__title {
  font-size: 20px;
  font-weight: 650;
  letter-spacing: 0.01em;
  color: var(--td-color-text);
}

.time-sharing__filter {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  margin: 18px 0 16px;
}

.time-sharing__device {
  width: 200px;
}

.time-sharing__date {
  width: 280px;
}

.time-sharing__granularity :deep(.el-radio-button__inner) {
  padding: 8px 18px;
}

.time-sharing__table {
  width: 100%;
}
</style>
