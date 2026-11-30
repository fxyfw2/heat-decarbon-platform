import { http } from '@/api/request'
import type {
  DispatchIndicators,
  DispatchStrategyList,
  ForecastReview,
  LoadForecastData,
  StrategyIssueBatch,
  StrategyIssueResult
} from '@/types/dispatch'

/**
 * 查询优化调度四项指标；指标固定当天，不接受日期参数。
 */
export function getDispatchIndicators(): Promise<DispatchIndicators> {
  return http.get<DispatchIndicators>('/dispatch/indicators')
}

/**
 * 查询 24 小时预测、实测与电价曲线；不传日期时后端取当天。
 */
export function getLoadForecast(date?: string): Promise<LoadForecastData> {
  return http.get<LoadForecastData>('/dispatch/load-forecast', date ? { date } : undefined)
}

/**
 * 查询调度策略卡片；不传日期时后端取当天，并在无策略时按规则补生成。
 */
export function getDispatchStrategies(date?: string): Promise<DispatchStrategyList> {
  return http.get<DispatchStrategyList>('/dispatch/strategies', date ? { date } : undefined)
}

/**
 * 单条下发策略；requestId 让服务端在重试时识别同一次确认动作。
 */
export function issueStrategy(strategyId: number, requestId: string): Promise<StrategyIssueResult> {
  return http.post<StrategyIssueResult>(`/dispatch/strategies/${strategyId}/issue`, { requestId })
}

/**
 * 一键全部下发指定日期（缺省当天）的待确认策略。
 */
export function issueAllStrategies(requestId: string, date?: string): Promise<StrategyIssueBatch> {
  return http.post<StrategyIssueBatch>(
    '/dispatch/issue-all',
    { requestId },
    date ? { params: { date } } : undefined
  )
}

/**
 * 查询 T+1 回看；不传日期时后端回看昨天。
 */
export function getForecastReview(date?: string): Promise<ForecastReview> {
  return http.get<ForecastReview>('/dispatch/review', date ? { date } : undefined)
}
