<template>
  <div class="carbon-chart">
    <div ref="container" class="carbon-chart__canvas carbon-chart__canvas--radar"></div>
    <span v-if="empty" class="carbon-chart__empty">暂无当月对标数据</span>
  </div>
</template>

<script setup lang="ts">
/**
 * 当月四维雷达：维度为系统能效、热泵能效、锅炉效率与月度减碳量，
 * 系列为实际值与目标值；目标值取行业基准表配置，缺值的维度不绘图。
 */
import { computed, watch } from 'vue'
import type { EChartsOption } from 'echarts'
import { CARBON_CHART_COLORS } from '@/config/carbon'
import { useEChart } from '@/composables/useEChart'
import type { CarbonRadar, CarbonRadarDimension } from '@/types/carbon'

const props = defineProps<{
  radar: CarbonRadar | null
}>()

const dimensions = computed<CarbonRadarDimension[]>(() => props.radar?.dimensions ?? [])

/**
 * 只画实际值与目标值都存在的维度：缺值的维度不进入雷达，
 * 避免用 0 伪造目标或实际值；不足 3 个维度时不构成雷达，显示空态。
 */
const plottedDimensions = computed(() => dimensions.value.filter(
  (dimension) => dimension.actual !== null && dimension.target !== null
))

const empty = computed(() => !props.radar?.month
  || plottedDimensions.value.length < 3)

const { container, render } = useEChart(buildOption)

watch(() => props.radar, render, { deep: true })

function buildOption(): EChartsOption | null {
  if (plottedDimensions.value.length < 3) {
    return null
  }
  return {
    animationDuration: 300,
    tooltip: { trigger: 'item' },
    legend: {
      top: 0,
      icon: 'roundRect',
      itemWidth: 12,
      itemHeight: 8,
      textStyle: { color: '#667085', fontSize: 12 }
    },
    radar: {
      center: ['50%', '57%'],
      radius: '62%',
      indicator: plottedDimensions.value.map((dimension) => ({
        name: `${dimension.label}（${dimension.unit}）`,
        max: axisMax(dimension)
      })),
      axisName: { color: '#667085', fontSize: 11 },
      splitLine: { lineStyle: { color: '#e4e7ec' } },
      splitArea: { areaStyle: { color: ['#ffffff', '#f9fafb'] } },
      axisLine: { lineStyle: { color: '#e4e7ec' } }
    },
    series: [
      {
        type: 'radar',
        symbolSize: 5,
        data: [
          {
            name: '本月实际',
            value: plottedDimensions.value.map((dimension) => dimension.actual),
            lineStyle: { width: 2, color: CARBON_CHART_COLORS.radarActual },
            itemStyle: { color: CARBON_CHART_COLORS.radarActual },
            areaStyle: { color: 'rgba(47, 107, 255, 0.18)' }
          },
          {
            name: '目标值',
            value: plottedDimensions.value.map((dimension) => dimension.target),
            lineStyle: { width: 1.5, type: 'dashed', color: CARBON_CHART_COLORS.radarTarget },
            itemStyle: { color: CARBON_CHART_COLORS.radarTarget },
            areaStyle: { color: 'rgba(247, 144, 9, 0.10)' }
          }
        ]
      }
    ]
  }
}

/**
 * 雷达各轴独立定标：取实际值与目标值的较大者上浮 20%，同为 0 时按 1 兜底。
 */
function axisMax(dimension: CarbonRadarDimension): number {
  const values = [dimension.actual, dimension.target]
    .filter((value): value is number => value !== null && value !== undefined)
  const peak = values.length > 0 ? Math.max(...values) : 1
  return Math.ceil(peak * 1.2 * 100) / 100
}
</script>

<style scoped>
.carbon-chart {
  position: relative;
}

.carbon-chart__canvas {
  width: 100%;
}

.carbon-chart__canvas--radar {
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
