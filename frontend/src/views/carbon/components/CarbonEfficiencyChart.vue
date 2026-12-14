<template>
  <div class="carbon-chart">
    <div ref="container" class="carbon-chart__canvas carbon-chart__canvas--efficiency"></div>
    <span v-if="empty" class="carbon-chart__empty">暂无能效聚合数据</span>
  </div>
</template>

<script setup lang="ts">
/**
 * 系统能效 12 个月对标折线：实际值实线，行业均值与行业先进值虚线。
 * 三项均取月度聚合快照，无数据月份按 null 断点。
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

const empty = computed(() => props.months.every((month) => month.systemCop === null))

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
      boundaryGap: false,
      data: props.months.map((month) => formatCarbonMonth(month.month)),
      axisLine: { lineStyle: { color: '#e4e7ec' } },
      axisTick: { show: false },
      axisLabel: { color: '#98a2b3', fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      scale: true,
      name: 'COP',
      nameTextStyle: { color: '#98a2b3', fontSize: 11 },
      axisLabel: { color: '#98a2b3', fontSize: 11 },
      splitLine: { lineStyle: { color: '#f2f4f7' } }
    },
    series: [
      {
        name: '实际能效',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        connectNulls: false,
        data: props.months.map((month) => month.systemCop),
        lineStyle: { width: 2, color: CARBON_CHART_COLORS.actual },
        itemStyle: { color: CARBON_CHART_COLORS.actual }
      },
      {
        name: '行业均值',
        type: 'line',
        symbol: 'none',
        connectNulls: false,
        data: props.months.map((month) => month.industryAvgCop),
        lineStyle: {
          width: 1.5,
          type: 'dashed',
          color: CARBON_CHART_COLORS.industryAvg
        }
      },
      {
        name: '行业先进值',
        type: 'line',
        symbol: 'none',
        connectNulls: false,
        data: props.months.map((month) => month.industryAdvancedCop),
        lineStyle: {
          width: 1.5,
          type: 'dashed',
          color: CARBON_CHART_COLORS.industryAdvanced
        }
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

.carbon-chart__canvas--efficiency {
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
