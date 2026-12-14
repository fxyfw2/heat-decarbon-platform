<template>
  <div class="carbon-chart">
    <div ref="container" class="carbon-chart__canvas carbon-chart__canvas--emission"></div>
    <span v-if="empty" class="carbon-chart__empty">暂无排放聚合数据</span>
  </div>
</template>

<script setup lang="ts">
/**
 * 基准排放与实际排放逐月柱状对比；减碳量即两根柱之差，与趋势图共用月度点位。
 */
import { computed, watch } from 'vue'
import type { EChartsOption } from 'echarts'
import { CARBON_CHART_COLORS } from '@/config/carbon'
import { useEChart } from '@/composables/useEChart'
import { formatCarbonMonth } from '@/utils/carbon'
import type { CarbonMonthPoint } from '@/types/carbon'

const props = defineProps<{
  months: CarbonMonthPoint[]
}>()

const empty = computed(() => props.months.every((month) => month.baseEmission === null))

const { container, render } = useEChart(buildOption)

watch(() => props.months, render, { deep: true })

function buildOption(): EChartsOption | null {
  if (props.months.length === 0) {
    return null
  }
  return {
    animationDuration: 300,
    grid: { left: 44, right: 18, top: 40, bottom: 28 },
    tooltip: { trigger: 'axis' },
    legend: {
      top: 0,
      icon: 'roundRect',
      itemWidth: 12,
      itemHeight: 8,
      textStyle: { color: '#667085', fontSize: 12 }
    },
    xAxis: {
      type: 'category',
      data: props.months.map((month) => formatCarbonMonth(month.month)),
      axisLine: { lineStyle: { color: '#e4e7ec' } },
      axisTick: { show: false },
      axisLabel: { color: '#98a2b3', fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      name: 'tCO₂',
      nameTextStyle: { color: '#98a2b3', fontSize: 11 },
      axisLabel: { color: '#98a2b3', fontSize: 11 },
      splitLine: { lineStyle: { color: '#f2f4f7' } }
    },
    series: [
      {
        name: '基准排放',
        type: 'bar',
        barMaxWidth: 22,
        data: props.months.map((month) => month.baseEmission),
        itemStyle: { color: CARBON_CHART_COLORS.baseEmission, borderRadius: [3, 3, 0, 0] }
      },
      {
        name: '实际排放',
        type: 'bar',
        barMaxWidth: 22,
        data: props.months.map((month) => month.actualEmission),
        itemStyle: { color: CARBON_CHART_COLORS.actualEmission, borderRadius: [3, 3, 0, 0] }
      }
    ]
  }
}
</script>

<style scoped>
.carbon-chart {
  position: relative;
}

.carbon-chart__canvas {
  width: 100%;
}

.carbon-chart__canvas--emission {
  height: 240px;
}

.carbon-chart__empty {
  position: absolute;
  top: 50%;
  left: 50%;
  font-size: 12px;
  color: var(--td-color-text-tertiary);
  transform: translate(-50%, -50%);
}
</style>
