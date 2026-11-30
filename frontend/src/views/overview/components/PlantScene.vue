<template>
  <div ref="container" class="plant-scene">
    <div
      v-if="statusHint"
      class="plant-scene__hint"
      :class="`plant-scene__hint--${appStore.realtimeStatus}`"
    >
      <el-icon><WarningFilled /></el-icon>
      <span>{{ statusHint }}</span>
    </div>

    <div class="plant-scene__legend">
      <span v-for="item in legend" :key="item.status" class="plant-legend__item">
        <i :style="{ backgroundColor: item.color }"></i>
        {{ item.label }}
      </span>
    </div>

    <div class="plant-scene__stamp">
      <span>{{ deviceCount }} 台设备</span>
      <span>遥测 {{ sceneUpdatedAt || '等待数据' }}</span>
    </div>

    <div v-if="!renderFailed && !snapshotLoaded" class="plant-scene__state">
      <template v-if="initialFailed">
        <span>组态数据加载失败，请重试</span>
        <el-button link type="primary" :loading="loading" @click="loadScene">重新加载</el-button>
      </template>
      <template v-else>
        <span class="plant-scene__loading" aria-hidden="true"></span>
        <span>正在加载组态数据…</span>
      </template>
    </div>
    <div v-else-if="!renderFailed && snapshotLoaded && deviceCount === 0" class="plant-scene__state">
      <span>暂无可展示的设备，请检查设备台账与布局配置</span>
    </div>

    <div v-if="renderFailed" class="plant-scene__fallback">
      <el-icon><Box /></el-icon>
      <strong>当前浏览器未启用 WebGL</strong>
      <span>请启用浏览器硬件加速后刷新页面；指标卡不受影响。</span>
    </div>

    <el-dialog
      v-model="detailVisible"
      :title="detailDevice ? detailDevice.name : '设备详情'"
      width="620px"
      append-to-body
    >
      <template v-if="detailDevice">
        <div class="device-detail__meta">
          <el-tag :type="detailStatus.tagType" effect="light">{{ detailStatus.label }}</el-tag>
          <span>{{ detailDevice.code }}</span>
          <span>{{ detailDevice.typeName || '未分类设备' }}</span>
          <span>{{ detailDevice.areaCode || '—' }} 区</span>
          <span>{{ detailDevice.location || '未登记位置' }}</span>
        </div>
        <el-table :data="detailDevice.points" size="small" height="300" empty-text="该设备暂无测点">
          <el-table-column prop="name" label="测点" min-width="150" />
          <el-table-column prop="code" label="位号" min-width="150" />
          <el-table-column label="最新值" min-width="110" align="right">
            <template #default="{ row }">{{ formatScenePoint(row) }}</template>
          </el-table-column>
          <el-table-column label="采集时间" min-width="150">
            <template #default="{ row }">{{ row.ts || '—' }}</template>
          </el-table-column>
          <el-table-column label="质量" width="70" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.quality === 0" type="danger" size="small">异常</el-tag>
              <span v-else-if="row.quality === 1">正常</span>
              <span v-else>—</span>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { Box, WarningFilled } from '@element-plus/icons-vue'
import { getScene } from '@/api/scene'
import { DEVICE_STATUS_META, SCENE_NODES, deviceStatusMeta } from '@/config/scene'
import { useAppStore } from '@/stores/app'
import type { SceneDevice } from '@/types/scene'
import { formatScenePoint } from '@/utils/scene'
import { PlantSceneRenderer } from '../scene/PlantSceneRenderer'

const REALTIME_HINTS: Record<string, string> = {
  connected: '',
  disconnected: '实时通道已断开，正在自动重连；标注保留最后一次数值',
  connecting: '实时通道连接中，标注暂显示最近一次数据',
  idle: '实时通道未连接，标注暂显示最近一次数据'
}

const appStore = useAppStore()
const container = ref<HTMLDivElement | null>(null)
const renderFailed = ref(false)
const detailVisible = ref(false)
const selectedCode = ref('')
const loading = ref(false)
const initialFailed = ref(false)

const legend = ['RUNNING', 'STOPPED', 'MAINTENANCE'].map((status) => {
  const meta = DEVICE_STATUS_META[status]
  return { status, label: meta.label, color: meta.css }
})

const sceneUpdatedAt = computed(() => appStore.sceneUpdatedAt)
const snapshotLoaded = computed(() => appStore.sceneSnapshot !== null)
const deviceCount = computed(() => appStore.sceneSnapshot?.devices
  .filter((device) => Boolean(SCENE_NODES[device.code])).length ?? 0)
const statusHint = computed(() => REALTIME_HINTS[appStore.realtimeStatus] ?? REALTIME_HINTS.idle)

const detailDevice = computed<SceneDevice | null>(() => {
  if (!selectedCode.value) {
    return null
  }
  return appStore.sceneSnapshot?.devices.find((device) => device.code === selectedCode.value) ?? null
})

const detailStatus = computed(() => deviceStatusMeta(detailDevice.value?.runStatus ?? 'STOPPED'))

let sceneRenderer: PlantSceneRenderer | null = null

watch(() => appStore.sceneSnapshot, (snapshot) => {
  if (snapshot) {
    sceneRenderer?.update(snapshot)
  }
})

watch(detailDevice, (device) => {
  if (!device) {
    detailVisible.value = false
  }
})

onMounted(() => {
  if (container.value) {
    try {
      sceneRenderer = new PlantSceneRenderer(container.value, {
        onClickDevice: openDetail,
        onUnsupported: () => {
          renderFailed.value = true
        }
      })
      if (appStore.sceneSnapshot) {
        sceneRenderer.update(appStore.sceneSnapshot)
      }
    } catch {
      renderFailed.value = true
    }
  }
  void loadScene()
})

onBeforeUnmount(() => {
  sceneRenderer?.dispose()
  sceneRenderer = null
})

async function loadScene(): Promise<void> {
  loading.value = true
  initialFailed.value = false
  try {
    // 快照按生成时间仲裁，接口结果不会覆盖请求期间先到的较新实时推送。
    appStore.applySceneSnapshot(await getScene())
  } catch {
    if (!appStore.sceneSnapshot) {
      initialFailed.value = true
    }
  } finally {
    loading.value = false
  }
}

function openDetail(code: string): void {
  selectedCode.value = code
  detailVisible.value = true
}
</script>

<style scoped>
.plant-scene {
  position: relative;
  flex: 1;
  width: 100%;
  height: 100%;
  min-height: 560px;
  overflow: hidden;
  background:
    radial-gradient(circle at 50% 40%, rgba(47, 107, 255, 0.1), transparent 62%),
    linear-gradient(180deg, #fbfcff 0%, #f3f7fe 100%);
}

.plant-scene :deep(canvas) {
  display: block;
  outline: none;
}

.plant-scene :deep(.plant-scene__labels) {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.plant-scene :deep(.plant-label) {
  position: absolute;
  top: 0;
  left: 0;
  display: flex;
  flex-direction: column;
  gap: 1px;
  min-width: 78px;
  padding: 3px 7px;
  border: 1px solid rgba(195, 212, 238, 0.95);
  border-left: 3px solid #98a2b3;
  border-radius: 6px;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 4px 12px rgba(23, 43, 99, 0.1);
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
  pointer-events: none;
  backdrop-filter: blur(2px);
}

.plant-scene :deep(.plant-label__name) {
  overflow: hidden;
  max-width: 120px;
  font-size: 9px;
  line-height: 1.3;
  color: var(--td-color-text-secondary);
  text-overflow: ellipsis;
}

.plant-scene :deep(.plant-label__value) {
  font-size: 11px;
  font-weight: 650;
  line-height: 1.25;
  color: var(--td-color-text);
}

.plant-scene :deep(.plant-area) {
  position: absolute;
  top: 0;
  left: 0;
  padding: 2px 8px;
  border: 1px dashed rgba(47, 107, 255, 0.35);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.7);
  font-size: 10px;
  letter-spacing: 0.04em;
  color: var(--td-color-text-tertiary);
  pointer-events: none;
}

.plant-scene__hint {
  position: absolute;
  top: 12px;
  left: 50%;
  z-index: 4;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 12px;
  border: 1px solid rgba(247, 144, 9, 0.35);
  border-radius: 999px;
  background: rgba(255, 251, 235, 0.95);
  font-size: 12px;
  color: #b54708;
  transform: translateX(-50%);
  backdrop-filter: blur(2px);
}

.plant-scene__hint--disconnected {
  border-color: rgba(240, 68, 56, 0.35);
  background: rgba(254, 243, 242, 0.95);
  color: var(--td-color-danger);
}

.plant-scene__legend {
  position: absolute;
  top: 12px;
  left: 14px;
  z-index: 3;
  display: flex;
  gap: 10px;
  padding: 4px 10px;
  border: 1px solid var(--td-color-border-light);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.85);
  font-size: 11px;
  color: var(--td-color-text-secondary);
}

.plant-legend__item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.plant-legend__item i {
  width: 8px;
  height: 8px;
  border-radius: 2px;
}

.plant-scene__stamp {
  position: absolute;
  top: 12px;
  right: 14px;
  z-index: 3;
  display: flex;
  gap: 12px;
  padding: 4px 10px;
  border: 1px solid var(--td-color-border-light);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.85);
  font-size: 11px;
  color: var(--td-color-text-tertiary);
  font-variant-numeric: tabular-nums;
}

.plant-scene__state {
  position: absolute;
  inset: 0;
  z-index: 3;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  background: rgba(247, 250, 255, 0.72);
  font-size: 13px;
  color: var(--td-color-text-secondary);
  pointer-events: none;
}

.plant-scene__state .el-button {
  pointer-events: auto;
}

.plant-scene__loading {
  width: 22px;
  height: 22px;
  border: 2px solid rgba(47, 107, 255, 0.2);
  border-top-color: var(--td-color-primary);
  border-radius: 50%;
  animation: plant-spin 0.9s linear infinite;
}

.plant-scene__fallback {
  position: absolute;
  inset: 0;
  z-index: 5;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  background: rgba(251, 252, 255, 0.94);
  color: var(--td-color-text-secondary);
}

.plant-scene__fallback .el-icon {
  font-size: 44px;
  color: var(--td-color-primary);
}

.plant-scene__fallback strong {
  font-size: 16px;
  color: var(--td-color-text);
}

.plant-scene__fallback span {
  font-size: 12px;
}

.device-detail__meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px 14px;
  margin-bottom: 12px;
  font-size: 12px;
  color: var(--td-color-text-secondary);
}

.device-detail__meta span:first-of-type {
  font-family: 'JetBrains Mono', 'Cascadia Code', Consolas, monospace;
  color: var(--td-color-text);
}

@keyframes plant-spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 1180px) {
  .plant-scene {
    min-height: 440px;
  }
}
</style>
