<template>
  <section class="forecast-panel">
    <header class="forecast-panel__head">
      <div class="forecast-panel__heading">
        <h2 class="forecast-panel__title">24h 负荷预测</h2>
        <p class="forecast-panel__subtitle">24h 热负荷与电价曲线</p>
      </div>
      <el-radio-group :model-value="viewMode" size="small" @change="handleViewChange">
        <el-radio-button
          v-for="option in DISPATCH_VIEW_OPTIONS"
          :key="option.value"
          :value="option.value"
        >
          {{ option.label }}
        </el-radio-button>
      </el-radio-group>
    </header>

    <div class="forecast-panel__body">
      <div ref="chartEl" v-loading="loading" class="forecast-panel__chart"></div>

      <div v-if="!loading && failed" class="forecast-panel__mask">
        <p class="forecast-panel__mask-text">负荷曲线加载失败，请检查后端服务或稍后重试。</p>
        <el-button type="primary" plain size="small" @click="emit('retry')">重试</el-button>
      </div>
      <div v-else-if="!loading && currentEmpty" class="forecast-panel__mask">
        <el-empty :description="emptyText" :image-size="64" />
      </div>
    </div>

    <footer class="forecast-panel__foot">
      <span>预测日期 {{ data?.date ?? '—' }}</span>
      <span v-if="data?.modelVersion">模型 {{ data.modelVersion }}</span>
      <span v-if="data?.generatedAt">生成于 {{ data.generatedAt }}</span>
      <span
        v-if="viewMode === 'ACTUAL' && data && !data.hasActual"
        class="forecast-panel__hint"
      >
        当日暂无实测运行数据
      </span>
    </footer>
  </section>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { DISPATCH_VIEW_OPTIONS } from '@/config/dispatch'
import type { DispatchViewMode, LoadForecastData } from '@/types/dispatch'
import { DispatchChart } from '../DispatchChart'

const props = defineProps<{
  data: LoadForecastData | null
  loading: boolean
  failed: boolean
}>()

const emit = defineEmits<{
  retry: []
}>()

const chartEl = ref<HTMLElement | null>(null)
const viewMode = ref<DispatchViewMode>('FORECAST')
let chart: DispatchChart | null = null

const currentEmpty = computed(() => {
  if (!props.data) {
    return !props.loading && !props.failed
  }
  return viewMode.value === 'FORECAST' ? !props.data.hasForecast : !props.data.hasActual
})

const emptyText = computed(() => (viewMode.value === 'FORECAST'
  ? '所选日期暂无热负荷预测数据'
  : '所选日期暂无实测运行数据'))

onMounted(() => {
  if (chartEl.value) {
    chart = new DispatchChart(chartEl.value)
    renderChart()
  }
})

onBeforeUnmount(() => {
  chart?.dispose()
  chart = null
})

watch(() => props.data, () => renderChart())
watch(viewMode, () => renderChart())

function renderChart(): void {
  if (!chart || !props.data) {
    return
  }
  chart.render(props.data, viewMode.value)
}

function handleViewChange(value: string | number | boolean | undefined): void {
  if (value === 'FORECAST' || value === 'ACTUAL') {
    viewMode.value = value
  }
}
</script>

<style scoped>
.forecast-panel {
  padding: 15px 18px 10px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.forecast-panel__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.forecast-panel__title {
  font-size: 15px;
  font-weight: 650;
  color: var(--td-color-text);
}

.forecast-panel__subtitle {
  margin-top: 2px;
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.forecast-panel__body {
  position: relative;
  margin-top: 6px;
}

.forecast-panel__chart {
  width: 100%;
  height: 336px;
}

.forecast-panel__mask {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  border-radius: var(--td-radius-sm);
  background: rgba(255, 255, 255, 0.92);
  text-align: center;
}

.forecast-panel__mask-text {
  font-size: 13px;
  color: var(--td-color-text-secondary);
}

.forecast-panel__foot {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  padding-top: 6px;
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.forecast-panel__hint {
  color: var(--td-color-warning);
}

@media (max-width: 960px) {
  .forecast-panel__chart {
    height: 300px;
  }
}
</style>
