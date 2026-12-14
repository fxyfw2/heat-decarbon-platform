import { onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import type { ECharts, EChartsOption } from 'echarts'

/**
 * ECharts 生命周期复用：容器挂载后初始化、随容器尺寸自适应、卸载时释放。
 *
 * <p>选项由调用方在 {@code render()} 时构建；返回 {@code null} 表示当前无数据，
 * 只清空画布而不重绘。调用方在数据变化时调用返回的 {@code render}。</p>
 */
export function useEChart(buildOption: () => EChartsOption | null) {
  const container = ref<HTMLDivElement | null>(null)

  let chart: ECharts | null = null

  let resizeObserver: ResizeObserver | null = null

  function render(): void {
    if (!chart) {
      return
    }
    const option = buildOption()
    if (option === null) {
      chart.clear()
      return
    }
    chart.setOption(option, true)
  }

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

  return { container, render }
}
