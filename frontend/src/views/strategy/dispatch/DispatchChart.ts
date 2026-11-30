import * as echarts from 'echarts'
import type { ECharts, EChartsOption, LineSeriesOption } from 'echarts'
import { DISPATCH_CHART_COLORS } from '@/config/dispatch'
import type { DispatchViewMode, LoadForecastData } from '@/types/dispatch'

/**
 * ECharts 提示框回调的最小字段，避免依赖内部类型路径。
 */
interface TooltipItem {
  axisValueLabel?: string
  name?: string
  seriesName?: string
  marker?: string
  value?: number | string | null
}

/**
 * 24 小时热负荷与电价双轴图。
 *
 * <p>实例与容器同生命周期：挂载时初始化并监听尺寸变化，卸载时释放实例与监听。
 * 预测视图只画预测面积与电价阶梯；实测对比视图追加实测折线与虚线预测，
 * 电价阶梯始终保留，便于对照策略生成依据。</p>
 */
export class DispatchChart {

  private readonly chart: ECharts

  private readonly resizeObserver: ResizeObserver

  private disposed = false

  constructor(container: HTMLElement) {
    this.chart = echarts.init(container)
    this.resizeObserver = new ResizeObserver(() => {
      if (!this.disposed) {
        this.chart.resize()
      }
    })
    this.resizeObserver.observe(container)
  }

  render(data: LoadForecastData, mode: DispatchViewMode): void {
    if (this.disposed) {
      return
    }
    this.chart.setOption(buildOption(data, mode), true)
  }

  dispose(): void {
    if (this.disposed) {
      return
    }
    this.disposed = true
    this.resizeObserver.disconnect()
    this.chart.dispose()
  }
}

function buildOption(data: LoadForecastData, mode: DispatchViewMode): EChartsOption {
  const series: LineSeriesOption[] = []
  if (mode === 'FORECAST') {
    series.push(forecastSeries(data, true))
  } else {
    series.push(actualSeries(data))
    series.push(forecastSeries(data, false))
  }
  if (data.prices.length > 0) {
    series.push(priceSeries(data))
  }

  return {
    grid: { left: 66, right: 74, top: 54, bottom: 40 },
    legend: {
      top: 4,
      right: 12,
      itemWidth: 12,
      itemHeight: 8,
      textStyle: { color: DISPATCH_CHART_COLORS.axisLabel, fontSize: 12 }
    },
    tooltip: {
      trigger: 'axis',
      confine: true,
      axisPointer: { type: 'line' },
      formatter: tooltipFormatter
    },
    xAxis: {
      type: 'category',
      data: resolveTimes(data),
      boundaryGap: false,
      axisLine: { lineStyle: { color: '#d0d5dd' } },
      axisTick: { show: false },
      axisLabel: {
        color: DISPATCH_CHART_COLORS.axisLabel,
        fontSize: 11,
        interval: 15
      }
    },
    yAxis: [
      {
        type: 'value',
        name: '热负荷（MW）',
        nameTextStyle: { color: DISPATCH_CHART_COLORS.axisLabel, fontSize: 11, padding: [0, 0, 6, 0] },
        min: 0,
        axisLabel: { color: DISPATCH_CHART_COLORS.axisLabel, fontSize: 11 },
        splitLine: { lineStyle: { color: DISPATCH_CHART_COLORS.splitLine } }
      },
      {
        type: 'value',
        name: '电价（元/kWh）',
        nameTextStyle: { color: DISPATCH_CHART_COLORS.axisLabel, fontSize: 11 },
        min: 0,
        axisLabel: { color: DISPATCH_CHART_COLORS.axisLabel, fontSize: 11 },
        splitLine: { show: false }
      }
    ],
    series
  }
}

/**
 * 96 点时间轴；预测缺失时退到实测，再退到电价，保证坐标轴与数据对齐。
 */
function resolveTimes(data: LoadForecastData): string[] {
  if (data.forecast.length > 0) {
    return data.forecast.map((point) => point.time)
  }
  if (data.actual.length > 0) {
    return data.actual.map((point) => point.time)
  }
  return data.prices.map((point) => point.time)
}

function forecastSeries(data: LoadForecastData, withArea: boolean): LineSeriesOption {
  return {
    name: '热负荷预测',
    type: 'line',
    data: data.forecast.map((point) => point.loadMw),
    yAxisIndex: 0,
    smooth: true,
    showSymbol: false,
    connectNulls: false,
    lineStyle: {
      width: withArea ? 2 : 1.5,
      type: withArea ? 'solid' : 'dashed',
      color: DISPATCH_CHART_COLORS.forecast
    },
    itemStyle: { color: DISPATCH_CHART_COLORS.forecast },
    areaStyle: withArea
      ? {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: DISPATCH_CHART_COLORS.forecastFillFrom },
            { offset: 1, color: DISPATCH_CHART_COLORS.forecastFillTo }
          ])
        }
      : undefined,
    z: 3
  }
}

function actualSeries(data: LoadForecastData): LineSeriesOption {
  return {
    name: '实测热负荷',
    type: 'line',
    data: data.actual.map((point) => point.loadMw),
    yAxisIndex: 0,
    smooth: false,
    showSymbol: false,
    connectNulls: false,
    lineStyle: { width: 2, color: DISPATCH_CHART_COLORS.actual },
    itemStyle: { color: DISPATCH_CHART_COLORS.actual },
    areaStyle: {
      color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: DISPATCH_CHART_COLORS.actualFillFrom },
        { offset: 1, color: DISPATCH_CHART_COLORS.actualFillTo }
      ])
    },
    z: 4
  }
}

function priceSeries(data: LoadForecastData): LineSeriesOption {
  return {
    name: '电价',
    type: 'line',
    data: data.prices.map((point) => point.price),
    yAxisIndex: 1,
    step: 'end',
    showSymbol: false,
    connectNulls: true,
    lineStyle: { width: 1.5, color: DISPATCH_CHART_COLORS.price },
    itemStyle: { color: DISPATCH_CHART_COLORS.price },
    z: 2
  }
}

function tooltipFormatter(params: unknown): string {
  const items = (Array.isArray(params) ? params : [params]) as TooltipItem[]
  if (items.length === 0) {
    return ''
  }
  const title = items[0].axisValueLabel ?? items[0].name ?? ''
  const lines = items.map((item) => {
    const numeric = typeof item.value === 'number' ? item.value : Number(item.value)
    const isPrice = item.seriesName === '电价'
    const text = Number.isFinite(numeric) ? numeric.toFixed(isPrice ? 4 : 3) : '—'
    const unit = isPrice ? ' 元/kWh' : ' MW'
    return `${item.marker ?? ''}${item.seriesName ?? ''}：${text}${unit}`
  })
  return [title, ...lines].join('<br/>')
}
