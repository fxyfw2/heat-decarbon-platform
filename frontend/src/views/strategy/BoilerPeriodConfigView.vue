<template>
  <section class="boiler-config">
    <header class="boiler-config__head">
      <h1 class="boiler-config__title">电极蒸汽锅炉运行时段配置</h1>
    </header>

    <div v-loading="loading" class="boiler-config__panel">
      <h2 class="boiler-config__panel-title">运行时段配置</h2>

      <div v-if="!loaded && !loading" class="boiler-config__empty boiler-config__empty--error">
        配置加载失败，请刷新页面后重试
      </div>
      <div v-else-if="loaded && periods.length === 0" class="boiler-config__empty">
        {{ canEdit ? '暂无运行时段，请点击下方“添加时段”' : '暂无运行时段配置' }}
      </div>

      <div
        v-for="(row, index) in periods"
        :key="row.key"
        class="boiler-config__row"
        :class="{ 'boiler-config__row--conflict': conflictKeys.has(row.key) }"
      >
        <label class="boiler-config__label">
          <span class="boiler-config__required">*</span>开始时段
        </label>
        <el-time-picker
          v-model="row.startTime"
          format="HH:mm"
          value-format="HH:mm"
          placeholder="选择时间"
          :clearable="false"
          :disabled="!canEdit || !loaded"
          class="boiler-config__time"
          @change="handleRowChange"
        />
        <label class="boiler-config__label">
          <span class="boiler-config__required">*</span>结束时段
        </label>
        <el-time-picker
          v-model="row.endTime"
          format="HH:mm"
          value-format="HH:mm"
          placeholder="选择时间"
          :clearable="false"
          :disabled="!canEdit || !loaded"
          class="boiler-config__time"
          @change="handleRowChange"
        />
        <label class="boiler-config__label">
          <span class="boiler-config__required">*</span>是否运行
        </label>
        <el-switch
          v-model="row.running"
          inline-prompt
          active-text="运行"
          inactive-text="停用"
          :width="58"
          :disabled="!canEdit || !loaded"
          class="boiler-config__switch"
          @change="handleRowChange"
        />
        <div class="boiler-config__spacer"></div>
        <el-button
          v-if="canEdit && loaded"
          plain
          type="danger"
          class="boiler-config__delete"
          @click="removeRow(index)"
        >
          <el-icon><Delete /></el-icon>
          <span>删除</span>
        </el-button>
      </div>

      <el-button v-if="canEdit && loaded" class="boiler-config__add" @click="addRow">
        <el-icon><Plus /></el-icon>
        <span>添加时段</span>
      </el-button>

      <p v-if="!canEdit && loaded" class="boiler-config__readonly">当前账号仅可查看运行时段配置</p>

      <div v-if="canEdit && loaded" class="boiler-config__actions">
        <el-button type="primary" :loading="saving" class="boiler-config__save" @click="handleSave">
          保存
        </el-button>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
/**
 * 电锅炉运行时段配置页。
 * 时段以半开区间 [开始, 结束) 表达，开始晚于结束时表示跨零点；
 * 保存前按与后端 BoilerPeriodServiceImpl#validate 一致的口径校验起止时间与重叠，并高亮冲突行。
 */
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Delete, Plus } from '@element-plus/icons-vue'
import { getBoilerPeriods, saveBoilerPeriods } from '@/api/boilerPeriod'
import { useUserStore } from '@/stores/user'
import type { BoilerPeriodPayloadItem, BoilerPeriodRow } from '@/types/boilerPeriod'

const MINUTES_PER_DAY = 24 * 60

const userStore = useUserStore()
const canEdit = computed(() => userStore.hasPermission('strategy:boiler:edit'))

const periods = ref<BoilerPeriodRow[]>([])
const loading = ref(true)
const loaded = ref(false)
const saving = ref(false)
const conflictKeys = ref<Set<number>>(new Set())

let rowSequence = 0

function nextRowKey(): number {
  rowSequence += 1
  return rowSequence
}

function clearConflict(): void {
  if (conflictKeys.value.size > 0) {
    conflictKeys.value = new Set()
  }
}

function handleRowChange(): void {
  clearConflict()
}

async function load(): Promise<void> {
  loading.value = true
  try {
    const list = await getBoilerPeriods()
    periods.value = list.map((item) => ({
      key: nextRowKey(),
      startTime: item.startTime,
      endTime: item.endTime,
      running: item.running
    }))
    loaded.value = true
    clearConflict()
  } catch {
    // 加载失败时保留行数据并禁用编辑，避免把“读取失败”误当成空配置后覆盖
    loaded.value = false
  } finally {
    loading.value = false
  }
}

function addRow(): void {
  periods.value.push({ key: nextRowKey(), startTime: '', endTime: '', running: true })
  clearConflict()
}

function removeRow(index: number): void {
  periods.value.splice(index, 1)
  clearConflict()
}

function toMinutes(value: string): number {
  const [hour, minute] = value.split(':')
  return Number(hour) * 60 + Number(minute)
}

interface TimeSegment {
  rowIndex: number
  start: number
  end: number
}

/**
 * 与后端一致的重叠校验：跨零点时段拆成 [开始, 24:00) 与 [00:00, 结束) 两段，
 * 按半开区间比较，首尾相接（如 13:50-22:00 与 22:00-13:50）不算冲突。
 */
function validateRows(): string | null {
  if (periods.value.length === 0) {
    return '请至少保留一条运行时段'
  }

  const segments: TimeSegment[] = []
  for (let i = 0; i < periods.value.length; i += 1) {
    const row = periods.value[i]
    if (!row.startTime || !row.endTime) {
      conflictKeys.value = new Set([row.key])
      return `第 ${i + 1} 条时段请选择开始与结束时间`
    }
    const start = toMinutes(row.startTime)
    const end = toMinutes(row.endTime)
    if (start === end) {
      conflictKeys.value = new Set([row.key])
      return `第 ${i + 1} 条时段的开始与结束时间不能相同`
    }
    if (start < end) {
      segments.push({ rowIndex: i, start, end })
    } else {
      segments.push({ rowIndex: i, start, end: MINUTES_PER_DAY })
      segments.push({ rowIndex: i, start: 0, end })
    }
  }

  for (let i = 0; i < segments.length; i += 1) {
    for (let j = i + 1; j < segments.length; j += 1) {
      const first = segments[i]
      const second = segments[j]
      if (first.rowIndex === second.rowIndex) {
        continue
      }
      if (first.start < second.end && second.start < first.end) {
        conflictKeys.value = new Set([periods.value[first.rowIndex].key, periods.value[second.rowIndex].key])
        const firstRow = Math.min(first.rowIndex, second.rowIndex) + 1
        const secondRow = Math.max(first.rowIndex, second.rowIndex) + 1
        return `第 ${firstRow} 条与第 ${secondRow} 条时段重叠，请调整`
      }
    }
  }

  return null
}

async function handleSave(): Promise<void> {
  const error = validateRows()
  if (error) {
    ElMessage.error(error)
    return
  }

  const payload: BoilerPeriodPayloadItem[] = periods.value.map((row) => ({
    startTime: row.startTime,
    endTime: row.endTime,
    running: row.running
  }))

  saving.value = true
  try {
    await saveBoilerPeriods(payload)
    ElMessage.success('运行时段配置已保存')
    await load()
  } catch {
    // 服务端校验信息已由请求拦截器提示，保留当前编辑内容
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  void load()
})
</script>

<style scoped>
.boiler-config {
  min-height: calc(100vh - 108px);
  padding: 20px 24px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-md);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.boiler-config__head {
  padding-bottom: 16px;
  border-bottom: 1px solid var(--td-color-border-light);
}

.boiler-config__title {
  font-size: 20px;
  font-weight: 650;
  letter-spacing: 0.01em;
  color: var(--td-color-text);
}

.boiler-config__panel {
  max-width: 960px;
  min-height: 280px;
  margin: 56px auto 0;
  padding: 24px 32px 28px;
  border: 1px solid #e3ebff;
  border-radius: var(--td-radius-md);
  background: #f7f9ff;
}

.boiler-config__panel-title {
  margin-bottom: 18px;
  font-size: 14px;
  font-weight: 600;
  color: var(--td-color-primary);
}

.boiler-config__empty {
  padding: 24px 0;
  text-align: center;
  font-size: 14px;
  color: var(--td-color-text-tertiary);
}

.boiler-config__empty--error {
  color: var(--td-color-danger);
}

.boiler-config__row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  margin-bottom: 12px;
  border: 1px solid transparent;
  border-radius: var(--td-radius-sm);
  transition: border-color 0.2s, background-color 0.2s;
}

.boiler-config__row--conflict {
  border-color: var(--td-color-danger);
  background: #fff4f3;
}

.boiler-config__label {
  flex: none;
  font-size: 14px;
  color: var(--td-color-text);
}

.boiler-config__required {
  margin-right: 2px;
  color: var(--td-color-danger);
}

.boiler-config__time {
  flex: none;
  width: 168px;
}

.boiler-config__switch {
  flex: none;
}

.boiler-config__spacer {
  flex: 1;
}

.boiler-config__delete {
  flex: none;
}

.boiler-config__add {
  width: 100%;
  margin-top: 4px;
  border-style: dashed;
  color: var(--td-color-primary);
}

.boiler-config__actions {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

.boiler-config__save {
  width: 128px;
}

.boiler-config__readonly {
  margin-top: 16px;
  text-align: center;
  font-size: 13px;
  color: var(--td-color-text-tertiary);
}
</style>
