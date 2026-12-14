<template>
  <section v-loading="loading" class="carbon-page">
    <header class="carbon-page__head">
      <div class="carbon-page__heading">
        <h1 class="carbon-page__title">能效碳排</h1>
        <p class="carbon-page__subtitle">
          按月度聚合核算供热量、减碳量与系统能效，并对标行业均值与先进值。
        </p>
      </div>
      <div class="carbon-page__actions">
        <span class="carbon-page__year">统计年度 {{ yearly?.year ?? '—' }}</span>
        <el-button
          type="primary"
          :icon="Download"
          :loading="exporting"
          :disabled="!canExport || yearly === null"
          @click="handleExport"
        >
          导出年度减碳报告
        </el-button>
      </div>
    </header>

    <p v-if="!canExport" class="carbon-page__notice">
      当前账号无导出权限，仅可查看年度指标与图表。
    </p>

    <div v-if="loadFailed" class="carbon-page__error">
      <span>能效碳排数据加载失败，请检查后端服务或稍后重试。</span>
      <el-button link type="primary" :loading="loading" @click="loadAll">重试</el-button>
    </div>

    <CarbonStatsCards :yearly="yearly" />

    <section class="carbon-panel carbon-panel--wide">
      <header class="carbon-panel__head">
        <h2>{{ CARBON_SECTION_TITLES.trend }}</h2>
        <span>柱：供热量（GJ） · 线：减碳量（tCO₂）</span>
      </header>
      <CarbonTrendChart :months="months" />
    </section>

    <div class="carbon-page__grid">
      <section class="carbon-panel">
        <header class="carbon-panel__head">
          <h2>{{ CARBON_SECTION_TITLES.efficiency }}</h2>
          <span>{{ efficiencyHint }}</span>
        </header>
        <CarbonEfficiencyChart :months="months" />
      </section>

      <section class="carbon-panel">
        <header class="carbon-panel__head">
          <h2>{{ CARBON_SECTION_TITLES.radar }}</h2>
          <span>{{ radarMonthText }}</span>
        </header>
        <CarbonRadarChart :radar="benchmark?.radar ?? null" />
      </section>

      <section class="carbon-panel">
        <header class="carbon-panel__head">
          <h2>{{ CARBON_SECTION_TITLES.emission }}</h2>
          <span>减碳量 = 基准排放 − 实际排放</span>
        </header>
        <CarbonEmissionChart :months="months" />
      </section>
    </div>
  </section>
</template>

<script setup lang="ts">
/**
 * 能效碳排页：顶部四项年度指标卡，中部月度供热量与减碳量组合图，
 * 底部三张对标图（能效折线、四维雷达、基准/实际排放柱图）。
 * 数据来自 `/carbon/yearly|trend|benchmark`，导出走 `/carbon/report/export`。
 */
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import CarbonEfficiencyChart from './components/CarbonEfficiencyChart.vue'
import CarbonEmissionChart from './components/CarbonEmissionChart.vue'
import CarbonRadarChart from './components/CarbonRadarChart.vue'
import CarbonStatsCards from './components/CarbonStatsCards.vue'
import CarbonTrendChart from './components/CarbonTrendChart.vue'
import {
  exportCarbonReport,
  getCarbonBenchmark,
  getCarbonTrend,
  getCarbonYearly
} from '@/api/carbon'
import { CARBON_SECTION_TITLES } from '@/config/carbon'
import { useUserStore } from '@/stores/user'
import { downloadBlob } from '@/utils/download'
import type { CarbonBenchmark, CarbonTrend, CarbonYearly } from '@/types/carbon'

const userStore = useUserStore()

const yearly = ref<CarbonYearly | null>(null)
const trend = ref<CarbonTrend | null>(null)
const benchmark = ref<CarbonBenchmark | null>(null)
const loading = ref(false)
const loadFailed = ref(false)
const exporting = ref(false)

const canExport = computed(() => userStore.hasPermission('carbon:export'))

const months = computed(() => trend.value?.months ?? [])

const radarMonthText = computed(() => (benchmark.value?.radar.month
  ? `取数月份 ${benchmark.value.radar.month}`
  : '取数月份 —'))

const efficiencyHint = computed(() => {
  const year = benchmark.value?.benchmarkYear
  const benchmarkText = year === null || year === undefined ? '基准未配置' : `基准年份 ${year}`
  return `${benchmarkText} · 实线实际 · 虚线行业均值/先进值`
})

onMounted(() => {
  void loadAll()
})

async function loadAll(): Promise<void> {
  loading.value = true
  loadFailed.value = false
  try {
    const [yearlyResult, trendResult, benchmarkResult] = await Promise.all([
      getCarbonYearly(),
      getCarbonTrend(),
      getCarbonBenchmark()
    ])
    yearly.value = yearlyResult
    trend.value = trendResult
    benchmark.value = benchmarkResult
  } catch {
    // 请求拦截器已提示失败原因，保留上一次成功数据
    loadFailed.value = true
  } finally {
    loading.value = false
  }
}

async function handleExport(): Promise<void> {
  if (!yearly.value) {
    return
  }
  exporting.value = true
  try {
    const year = yearly.value.year
    const blob = await exportCarbonReport(year)
    downloadBlob(blob, `年度减碳报告-${year}.xlsx`)
    ElMessage.success('年度减碳报告已导出')
  } catch {
    // 请求拦截器已提示失败原因
  } finally {
    exporting.value = false
  }
}
</script>

<style scoped>
.carbon-page {
  min-height: calc(100vh - 108px);
  padding: 20px 24px 24px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.carbon-page__head {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--td-color-border-light);
}

.carbon-page__title {
  font-size: 20px;
  font-weight: 650;
  letter-spacing: 0.01em;
  color: var(--td-color-text);
}

.carbon-page__subtitle {
  margin-top: 4px;
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.carbon-page__actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.carbon-page__year {
  font-size: 12px;
  color: var(--td-color-text-secondary);
}

.carbon-page__notice {
  margin-top: 10px;
  padding: 8px 12px;
  border: 1px dashed var(--td-color-border);
  border-radius: var(--td-radius-sm);
  background: #fafbfc;
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.carbon-page__error {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: 10px;
  padding: 8px 12px;
  border: 1px solid rgba(240, 68, 56, 0.25);
  border-radius: var(--td-radius-sm);
  background: #fef3f2;
  font-size: 12px;
  color: var(--td-color-danger);
}

.carbon-panel {
  padding: 16px 18px 12px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
}

.carbon-panel--wide {
  margin-top: 8px;
}

.carbon-panel__head {
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  justify-content: space-between;
  gap: 6px 12px;
  margin-bottom: 6px;
}

.carbon-panel__head h2 {
  font-size: 15px;
  font-weight: 600;
  color: var(--td-color-text);
}

.carbon-panel__head span {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.carbon-page__grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  margin-top: 16px;
}

@media (max-width: 1360px) {
  .carbon-page__grid {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 980px) {
  .carbon-page__grid {
    grid-template-columns: 1fr;
  }
}
</style>
