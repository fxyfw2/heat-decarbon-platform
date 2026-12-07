<template>
  <div ref="container" class="health-trend-chart"></div>
</template>

<script setup lang="ts">
/**
 * 健康分历史趋势折线图：横轴为评估日期，纵轴 0-100，并绘制低分阈值虚线。
 */
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'
import type { ECharts, EChartsOption } from 'echarts'
import type { HealthTrendPoint } from '@/types/health'

const props = defineProps<{
  points: HealthTrendPoint[]
  threshold: number
}>()

const container = ref<HTMLDivElement | null>(null)

let chart: ECharts | null = null

let resizeObserver: ResizeObserver | null = null

onMounted(() => {
  if (!container.value) {
    return
  }
  chart = echarts.init(container.value)
  resizeObserver = new ResizeObserver(() => chart?.resize())
  resizeObserver.observe(container.value)
  render()
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
  resizeObserver = null
  chart?.dispose()
  chart = null
})

watch(() => props.points, render, { deep: true })

watch(() => props.threshold, render)

function render(): void {
  if (!chart) {
    return
  }
  if (props.points.length === 0) {
    chart.clear()
    return
  }
  const option: EChartsOption = {
    animationDuration: 300,
    grid: { left: 40, right: 18, top: 20, bottom: 28 },
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: props.points.map((point) => point.assessDate.slice(5)),
      axisLine: { lineStyle: { color: '#e4e7ec' } },
      axisTick: { show: false },
      axisLabel: { color: '#98a2b3', fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      min: 0,
      max: 100,
      splitNumber: 4,
      axisLabel: { color: '#98a2b3', fontSize: 11 },
      splitLine: { lineStyle: { color: '#f2f4f7' } }
    },
    series: [
      {
        name: '健康分',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        data: props.points.map((point) => Number(point.healthScore)),
        lineStyle: { width: 2, color: '#2f6bff' },
        itemStyle: { color: '#2f6bff' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(47, 107, 255, 0.22)' },
            { offset: 1, color: 'rgba(47, 107, 255, 0.02)' }
          ])
        },
        markLine: {
          silent: true,
          symbol: 'none',
          lineStyle: { type: 'dashed', color: '#f04438' },
          label: {
            formatter: `阈值 ${props.threshold}`,
            position: 'insideEndTop',
            color: '#f04438',
            fontSize: 10
          },
          data: [{ yAxis: Number(props.threshold) }]
        }
      }
    ]
  }
  chart.setOption(option, true)
}
</script>

<style scoped>
.health-trend-chart {
  width: 100%;
  height: 190px;
}
</style>
