<template>
  <div class="carbon-chart">
    <div ref="container" class="carbon-chart__canvas carbon-chart__canvas--trend"></div>
    <span v-if="empty" class="carbon-chart__empty">暂无聚合数据</span>
  </div>
</template>

<script setup lang="ts">
/**
 * 月度供热量（柱）与减碳量（折线）组合图：双 Y 轴，无数据月份留空。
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

const empty = computed(() => props.months.every((month) => !month.hasData))

const { container, render } = useEChart(buildOption)

watch(() => props.months, render, { deep: true })

function buildOption(): EChartsOption | null {
  if (props.months.length === 0) {
    return null
  }
  return {
    animationDuration: 300,
    grid: { left: 52, right: 52, top: 36, bottom: 28 },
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
    yAxis: [
      {
        type: 'value',
        name: 'GJ',
        nameTextStyle: { color: '#98a2b3', fontSize: 11 },
        axisLabel: { color: '#98a2b3', fontSize: 11 },
        splitLine: { lineStyle: { color: '#f2f4f7' } }
      },
      {
        type: 'value',
        name: 'tCO₂',
        nameTextStyle: { color: '#98a2b3', fontSize: 11 },
        axisLabel: { color: '#98a2b3', fontSize: 11 },
        splitLine: { show: false }
      }
    ],
    series: [
      {
        name: '供热量',
        type: 'bar',
        barMaxWidth: 26,
        data: props.months.map((month) => month.heatGj),
        itemStyle: { color: CARBON_CHART_COLORS.heat, borderRadius: [4, 4, 0, 0] }
      },
      {
        name: '减碳量',
        type: 'line',
        yAxisIndex: 1,
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        connectNulls: false,
        data: props.months.map((month) => month.reductionT),
        lineStyle: { width: 2, color: CARBON_CHART_COLORS.reduction },
        itemStyle: { color: CARBON_CHART_COLORS.reduction }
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

.carbon-chart__canvas--trend {
  height: 260px;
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
