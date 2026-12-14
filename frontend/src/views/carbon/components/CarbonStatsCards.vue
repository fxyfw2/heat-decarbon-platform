<template>
  <div class="carbon-stats">
    <div class="carbon-stats__card carbon-stats__card--heat">
      <div class="carbon-stats__body">
        <span class="carbon-stats__value carbon-stats__value--primary">
          {{ formatCarbonValue(yearly?.heatGj, 0) }}
        </span>
        <span class="carbon-stats__label">年度供热量 <em>GJ</em></span>
        <span class="carbon-stats__hint">{{ rangeText }}</span>
      </div>
      <el-icon class="carbon-stats__icon"><Odometer /></el-icon>
    </div>

    <div class="carbon-stats__card carbon-stats__card--reduction">
      <div class="carbon-stats__body">
        <span class="carbon-stats__value carbon-stats__value--success">
          {{ formatCarbonValue(yearly?.reductionT, 1) }}
        </span>
        <span class="carbon-stats__label">年度减碳量 <em>tCO₂</em></span>
        <span class="carbon-stats__hint">{{ reductionHint }}</span>
      </div>
      <el-icon class="carbon-stats__icon"><TrendCharts /></el-icon>
    </div>

    <div class="carbon-stats__card carbon-stats__card--cop">
      <div class="carbon-stats__body">
        <span class="carbon-stats__value carbon-stats__value--warning">
          {{ formatCarbonValue(yearly?.systemCop, 2) }}
        </span>
        <span class="carbon-stats__label">系统能效 <em>COP</em></span>
        <span class="carbon-stats__hint">年度供热量 ÷ 系统电量折热量</span>
      </div>
      <el-icon class="carbon-stats__icon"><DataLine /></el-icon>
    </div>

    <div class="carbon-stats__card carbon-stats__card--waste">
      <div class="carbon-stats__body">
        <span class="carbon-stats__value carbon-stats__value--info">
          {{ formatCarbonValue(yearly?.wasteHeatGj, 0) }}
        </span>
        <span class="carbon-stats__label">余热回收贡献 <em>GJ</em></span>
        <span class="carbon-stats__hint">按余热回收占比参数估算</span>
      </div>
      <el-icon class="carbon-stats__icon"><Files /></el-icon>
    </div>
  </div>
</template>

<script setup lang="ts">
/**
 * 能效碳排四项年度指标卡：数值全部取年度接口，等于各月聚合之和。
 */
import { computed } from 'vue'
import { DataLine, Files, Odometer, TrendCharts } from '@element-plus/icons-vue'
import { formatCarbonRange, formatCarbonValue } from '@/utils/carbon'
import type { CarbonYearly } from '@/types/carbon'

const props = defineProps<{
  yearly: CarbonYearly | null
}>()

const rangeText = computed(() => formatCarbonRange(
  props.yearly?.startMonth ?? null,
  props.yearly?.endMonth ?? null
))

const reductionHint = computed(() => {
  const target = props.yearly?.reductionTargetT
  if (target === null || target === undefined) {
    return '年度减碳目标未配置'
  }
  const rate = props.yearly?.reductionCompletionRate
  const rateText = rate === null || rate === undefined ? '—' : `${formatCarbonValue(rate, 1)}%`
  return `年度目标 ${formatCarbonValue(target, 0)} tCO₂ · 年累计完成 ${rateText}`
})
</script>

<style scoped>
.carbon-stats {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin: 18px 0 8px;
}

.carbon-stats__card {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 104px;
  padding: 18px 22px;
  overflow: hidden;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
}

.carbon-stats__card--heat {
  border-color: #cfe0ff;
  background: linear-gradient(135deg, #f5f9ff, #e4f0ff);
}

.carbon-stats__card--reduction {
  border-color: #c9ece6;
  background: linear-gradient(135deg, #f5fdfb, #e3f7f3);
}

.carbon-stats__card--cop {
  border-color: #ffe2bd;
  background: linear-gradient(135deg, #fffaf2, #fdf0dc);
}

.carbon-stats__card--waste {
  border-color: #e3dcff;
  background: linear-gradient(135deg, #f8f6ff, #eee9ff);
}

.carbon-stats__body {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.carbon-stats__value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1.1;
}

.carbon-stats__value--primary {
  color: var(--td-color-primary);
}

.carbon-stats__value--success {
  color: #0e9384;
}

.carbon-stats__value--warning {
  color: var(--td-color-warning);
}

.carbon-stats__value--info {
  color: #6f4bd8;
}

.carbon-stats__label {
  font-size: 13px;
  color: var(--td-color-text-secondary);
  white-space: nowrap;
}

.carbon-stats__label em {
  font-style: normal;
  color: var(--td-color-text-tertiary);
}

.carbon-stats__hint {
  overflow: hidden;
  font-size: 12px;
  color: var(--td-color-text-tertiary);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.carbon-stats__icon {
  flex: none;
  margin-left: 10px;
  font-size: 46px;
  color: currentColor;
  opacity: 0.18;
}

@media (max-width: 1280px) {
  .carbon-stats {
    grid-template-columns: 1fr 1fr;
  }
}
</style>
