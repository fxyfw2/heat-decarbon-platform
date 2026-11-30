/**
 * 3D 组态静态布局：设备坐标、朝向与管线走向。
 *
 * <p>坐标属于展示配置，不进入数据库；后端只下发设备编码、运行状态与测点值，
 * 前端按编码匹配节点，因此增删设备不影响管线与相机。单位为场景任意长度，
 * 地面为 X-Z 平面，Y 轴向上。</p>
 */

export type SceneNodeKind =
  | 'pump'
  | 'heatPump'
  | 'boiler'
  | 'aux'
  | 'tank'
  | 'heatExchanger'
  | 'wasteHeat'
  | 'meter'

/**
 * 设备类型编码到几何类型的映射；未知类型按计量仪表绘制，避免新增设备直接消失。
 */
export const DEVICE_KIND_BY_TYPE: Record<string, SceneNodeKind> = {
  HEAT_PUMP: 'heatPump',
  BOILER: 'boiler',
  CIRCULATOR: 'pump',
  WASTE_HEAT: 'wasteHeat',
  TANK: 'tank',
  HEAT_EXCHANGER: 'heatExchanger',
  METER: 'meter'
}

export interface DeviceStatusMeta {
  label: string
  color: number
  emissive: number
  intensity: number
  css: string
  tagType: 'success' | 'info' | 'warning'
}

/**
 * 设备状态文案、颜色与标签类型；场景着色、图例、列表标签共用一份定义。
 */
export const DEVICE_STATUS_META: Record<string, DeviceStatusMeta> = {
  RUNNING: { label: '运行', color: 0x2f6bff, emissive: 0x0b2a6f, intensity: 0.22, css: '#2f6bff', tagType: 'success' },
  STOPPED: { label: '停机', color: 0x9aa4b2, emissive: 0x000000, intensity: 0, css: '#9aa4b2', tagType: 'info' },
  MAINTENANCE: { label: '检修', color: 0xf79009, emissive: 0x5a2d00, intensity: 0.22, css: '#f79009', tagType: 'warning' }
}

/**
 * 未知状态按停机处理，避免新增状态码时设备被误显示为运行。
 */
export function deviceStatusMeta(status: string): DeviceStatusMeta {
  return DEVICE_STATUS_META[status] ?? DEVICE_STATUS_META.STOPPED
}

export interface SceneNodeLayout {
  code: string
  position: [number, number, number]
  scale: number
  /** 覆盖类型默认几何，用于同一类型下的辅机等差异造型。 */
  kind?: SceneNodeKind
  /** 标注相对设备顶部的抬高量；密集设备交错设置，减少卡片重叠。 */
  labelOffsetY?: number
  /** 标注展示的关键测点，按顺序拼接；为空时展示运行状态。 */
  labelPoints: string[]
}

/**
 * 设备布局：左侧为 G 区循环泵与热泵，中部为蓄热罐与余热回收，右侧为 H 区锅炉与换热器。
 */
export const SCENE_NODE_LIST: SceneNodeLayout[] = [
  { code: 'CP-6-1', position: [-7.0, 0, 3.6], scale: 1.0, labelOffsetY: 0.3, labelPoints: ['POWER.CP61.KW'] },
  { code: 'CP-6-2', position: [-5.7, 0, 3.6], scale: 1.0, labelOffsetY: 1.15, labelPoints: ['POWER.CP62.KW'] },
  { code: 'CP-3-1', position: [-4.4, 0, 3.6], scale: 0.9, labelOffsetY: 0.3, labelPoints: ['POWER.CP31.KW'] },
  { code: 'CP-3-2', position: [-3.1, 0, 3.6], scale: 0.9, labelOffsetY: 1.15, labelPoints: ['POWER.CP32.KW'] },
  { code: 'CP-4-1', position: [-5.6, 0, 2.0], scale: 0.82, labelOffsetY: 0.3, labelPoints: ['POWER.CP41.KW'] },
  { code: 'CP-4-2', position: [-4.3, 0, 2.0], scale: 0.82, labelOffsetY: 1.15, labelPoints: ['POWER.CP42.KW'] },
  { code: 'HP-001', position: [-0.9, 0, 3.9], scale: 1.16, labelOffsetY: 0.55, labelPoints: ['TEMP.HP001.SUPPLY', 'POWER.HP001.KW'] },
  { code: 'HP-002', position: [1.2, 0, 4.7], scale: 0.94, labelPoints: [] },
  { code: 'WH-001', position: [-2.5, 0, 0.2], scale: 1.0, labelPoints: ['TEMP.WH001.OUT'] },
  { code: 'TANK-001', position: [0.8, 0, 0.3], scale: 1.3, labelOffsetY: 1.3, labelPoints: ['LEVEL.TANK001.PCT', 'TEMP.TANK001.C'] },
  { code: 'EB-001', position: [3.4, 0, 1.5], scale: 1.15, labelOffsetY: 0.65, labelPoints: ['PRESS.EB001.STEAM', 'POWER.EB001.KW'] },
  { code: 'EB-001-AUX', position: [5.1, 0, 2.9], scale: 0.72, kind: 'aux', labelPoints: ['POWER.EB001AUX.KW'] },
  { code: 'HX-001', position: [-2.3, 0, -2.6], scale: 1.08, labelPoints: ['TEMP.HX001.OUT', 'FLOW.HX001.M3H'] },
  { code: 'HX-002', position: [2.5, 0, -2.6], scale: 1.08, labelPoints: ['TEMP.HX002.OUT', 'FLOW.HX002.M3H'] },
  { code: 'FT-G-001', position: [6.3, 0, -1.7], scale: 0.8, labelPoints: ['FLOW.G.001'] },
  { code: 'FT-H-001', position: [6.3, 0, 0.1], scale: 0.8, labelPoints: ['FLOW.H.001'] },
  { code: 'FT-TERM-001', position: [6.3, 0, 1.9], scale: 0.8, labelPoints: ['FLOW.TERM.001'] }
]

/**
 * 按设备编码索引布局，渲染时直接查找。
 */
export const SCENE_NODES: Record<string, SceneNodeLayout> = Object.fromEntries(
  SCENE_NODE_LIST.map((node) => [node.code, node])
)

export interface ScenePipeLayout {
  points: Array<[number, number, number]>
  color: number
  radius?: number
}

/**
 * 管线走向：蓝色为热水供回水，橙色为蒸汽，紫色为余热回收。
 */
export const SCENE_PIPES: ScenePipeLayout[] = [
  {
    points: [
      [-0.9, 0.55, 3.1],
      [-0.9, 0.55, 1.5],
      [0.1, 0.55, 1.2],
      [0.6, 0.55, 1.1]
    ],
    color: 0x2f6bff
  },
  {
    points: [
      [1.0, 0.5, 1.0],
      [0.1, 0.5, 0.0],
      [-2.3, 0.5, -0.5],
      [-2.3, 0.5, -1.7]
    ],
    color: 0x2f6bff
  },
  {
    points: [
      [1.1, 0.5, 1.0],
      [2.5, 0.5, -0.5],
      [2.5, 0.5, -1.7]
    ],
    color: 0x4f83ff
  },
  {
    points: [
      [-7.0, 0.22, 2.9],
      [-7.0, 0.22, 1.1],
      [-0.9, 0.22, 1.1],
      [-0.9, 0.22, 3.0]
    ],
    color: 0x5b8def,
    radius: 0.045
  },
  {
    points: [
      [-5.6, 0.22, 2.9],
      [-5.6, 0.22, 1.1]
    ],
    color: 0x5b8def,
    radius: 0.04
  },
  {
    points: [
      [-4.3, 0.22, 2.9],
      [-4.3, 0.22, 1.1]
    ],
    color: 0x5b8def,
    radius: 0.04
  },
  {
    points: [
      [3.4, 0.95, 0.75],
      [2.5, 0.95, 0.2],
      [2.5, 0.95, -1.6]
    ],
    color: 0xf79009
  },
  {
    points: [
      [3.4, 0.9, -0.2],
      [-2.3, 0.9, -0.2],
      [-2.3, 0.9, -1.6]
    ],
    color: 0xf79009
  },
  {
    points: [
      [2.5, 0.7, -3.5],
      [6.3, 0.7, -3.5],
      [6.3, 0.7, -1.7]
    ],
    color: 0xf79009,
    radius: 0.045
  },
  {
    points: [
      [-2.3, 0.7, -3.5],
      [6.3, 0.7, -3.5]
    ],
    color: 0xf79009,
    radius: 0.045
  },
  {
    points: [
      [6.3, 0.7, 1.9],
      [6.3, 0.7, 3.2]
    ],
    color: 0xf79009,
    radius: 0.04
  },
  {
    points: [
      [5.1, 0.35, 2.4],
      [4.0, 0.35, 1.9]
    ],
    color: 0x8a94a6,
    radius: 0.035
  },
  {
    points: [
      [-2.5, 0.45, 0.9],
      [-2.5, 0.45, 3.0],
      [-1.5, 0.45, 3.5]
    ],
    color: 0x7a5af8,
    radius: 0.045
  }
]

/**
 * 分区地面标识，帮助在等距视角下区分 G 区与 H 区。
 */
export const SCENE_AREA_LABELS: Array<{ text: string; position: [number, number, number] }> = [
  { text: 'G 区 · 热泵与循环泵', position: [-5.2, 0.05, 5.0] },
  { text: 'H 区 · 锅炉与换热器', position: [3.6, 0.05, -4.3] }
]
