import type { Component } from 'vue'
import type { RouteRecordRaw } from 'vue-router'
import {
  DataLine,
  Message,
  Odometer,
  SetUp,
  Tickets,
  Tools,
  TrendCharts
} from '@element-plus/icons-vue'

/**
 * 导航模块元数据。页面自身的标题、路径与权限码只登记在 PAGE_ROUTES，
 * 此处只保留模块级展示信息；模块是否显示由该模块下可访问的页面决定。
 */
export interface ModuleMeta {
  key: string
  title: string
  icon: Component
  order: number
}

export const MODULE_META: ModuleMeta[] = [
  { key: 'overview', title: '运行总览', icon: Odometer, order: 1 },
  { key: 'settlement', title: '账单结算', icon: Tickets, order: 2 },
  { key: 'analysis', title: '数据分析', icon: DataLine, order: 3 },
  { key: 'strategy', title: '运行策略配置', icon: SetUp, order: 4 },
  { key: 'ops', title: '设备运维', icon: Tools, order: 5 },
  { key: 'carbon', title: '能效碳排', icon: TrendCharts, order: 6 },
  { key: 'subscription', title: '报表订阅', icon: Message, order: 7 }
]

const ModulePlaceholder = () => import('@/views/common/ModulePlaceholderView.vue')
const OverviewView = () => import('@/views/overview/OverviewView.vue')
const SettlementQueryView = () => import('@/views/settlement/SettlementQueryView.vue')
const SettlementSettleView = () => import('@/views/settlement/SettlementSettleView.vue')
const DispatchView = () => import('@/views/strategy/DispatchView.vue')
const PriceConfigView = () => import('@/views/strategy/PriceConfigView.vue')
const BoilerPeriodConfigView = () => import('@/views/strategy/BoilerPeriodConfigView.vue')
const TimeSharingEnergyView = () => import('@/views/analysis/TimeSharingEnergyView.vue')
const EnergyByDeviceView = () => import('@/views/analysis/EnergyByDeviceView.vue')
const RunDataView = () => import('@/views/analysis/RunDataView.vue')
const AlarmView = () => import('@/views/ops/alarm/AlarmView.vue')
const WorkOrderView = () => import('@/views/ops/workorder/WorkOrderView.vue')
const DeviceHealthView = () => import('@/views/ops/health/DeviceHealthView.vue')
const CarbonView = () => import('@/views/carbon/CarbonView.vue')
const ForbiddenView = () => import('@/views/error/ForbiddenView.vue')
const NotFoundView = () => import('@/views/error/NotFoundView.vue')

/**
 * 登录后的全部页面路由，同时是顶部导航的唯一来源。
 * 页面标题与权限码与 db/data.sql 的 sys_permission 菜单权限点一一对应。
 */
export const PAGE_ROUTES: RouteRecordRaw[] = [
  {
    path: 'overview',
    name: 'overview',
    component: OverviewView,
    meta: { title: '运行总览', permission: 'monitor:view', module: 'overview', navOrder: 1 }
  },
  {
    path: 'settlement/query',
    name: 'settlement-query',
    component: SettlementQueryView,
    meta: { title: '对账查询', permission: 'settlement:query', module: 'settlement', navOrder: 1 }
  },
  {
    path: 'settlement/settle',
    name: 'settlement-settle',
    component: SettlementSettleView,
    meta: { title: '对账结算', permission: 'settlement:settle', module: 'settlement', navOrder: 2 }
  },
  {
    path: 'analysis/sharing',
    name: 'analysis-sharing',
    component: TimeSharingEnergyView,
    meta: { title: '分时能耗', permission: 'analysis:sharing', module: 'analysis', navOrder: 1 }
  },
  {
    path: 'analysis/energy',
    name: 'analysis-energy',
    component: EnergyByDeviceView,
    meta: { title: '能耗数据', permission: 'analysis:energy', module: 'analysis', navOrder: 2 }
  },
  {
    path: 'analysis/run',
    name: 'analysis-run',
    component: RunDataView,
    meta: { title: '运行数据', permission: 'analysis:run', module: 'analysis', navOrder: 3 }
  },
  {
    path: 'strategy/dispatch',
    name: 'strategy-dispatch',
    component: DispatchView,
    meta: { title: '优化调度', permission: 'strategy:dispatch', module: 'strategy', navOrder: 1 }
  },
  {
    path: 'strategy/price',
    name: 'strategy-price',
    component: PriceConfigView,
    meta: { title: '电价配置', permission: 'strategy:price', module: 'strategy', navOrder: 2 }
  },
  {
    path: 'strategy/boiler',
    name: 'strategy-boiler',
    component: BoilerPeriodConfigView,
    meta: { title: '电锅炉运行配置', permission: 'strategy:boiler', module: 'strategy', navOrder: 3 }
  },
  {
    path: 'ops/alarm',
    name: 'ops-alarm',
    component: AlarmView,
    meta: { title: '告警记录', permission: 'ops:alarm', module: 'ops', navOrder: 1 }
  },
  {
    path: 'ops/workorder',
    name: 'ops-workorder',
    component: WorkOrderView,
    meta: { title: '维保工单', permission: 'ops:workorder', module: 'ops', navOrder: 2 }
  },
  {
    path: 'ops/health',
    name: 'ops-health',
    component: DeviceHealthView,
    meta: { title: '设备健康', permission: 'ops:health', module: 'ops', navOrder: 3 }
  },
  {
    path: 'carbon',
    name: 'carbon',
    component: CarbonView,
    meta: { title: '能效碳排', permission: 'carbon:view', module: 'carbon', navOrder: 1 }
  },
  {
    path: 'subscription',
    name: 'subscription',
    component: ModulePlaceholder,
    meta: { title: '报表订阅', permission: 'subscription:view', module: 'subscription', navOrder: 1 }
  },
  {
    path: '403',
    name: 'forbidden',
    component: ForbiddenView,
    meta: { title: '无访问权限' }
  },
  {
    path: '404',
    name: 'not-found',
    component: NotFoundView,
    meta: { title: '页面不存在' }
  }
]
