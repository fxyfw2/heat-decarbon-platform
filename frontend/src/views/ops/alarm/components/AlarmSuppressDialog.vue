<template>
  <FormDialog
    v-model="visible"
    title="新增告警抑制"
    width="560px"
    :loading="loading"
    confirm-text="确定抑制"
    @confirm="submit"
  >
    <el-form label-width="100px" class="alarm-suppress-form">
      <el-form-item label="设备">
        <span>{{ alarm?.deviceName || '--' }}</span>
      </el-form-item>
      <el-form-item label="告警内容">
        <span class="alarm-suppress-form__content">{{ alarm?.alarmContent || '--' }}</span>
      </el-form-item>
      <el-form-item label="抑制范围">
        <el-radio-group v-model="form.scope">
          <el-radio value="ALARM">仅本条告警</el-radio>
          <el-radio value="DEVICE">该设备全部告警</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="抑制原因" required>
        <el-input
          v-model="form.suppressReason"
          type="textarea"
          :rows="3"
          maxlength="255"
          show-word-limit
          placeholder="例如：传感器偶发跳变，待备件更换"
        />
      </el-form-item>
      <el-form-item label="生效期" required>
        <el-date-picker
          v-model="form.period"
          type="datetimerange"
          value-format="YYYY-MM-DD HH:mm:ss"
          range-separator="至"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          class="alarm-suppress-form__period"
        />
      </el-form-item>
    </el-form>
  </FormDialog>
</template>

<script setup lang="ts">
/**
 * 新增告警抑制弹窗：从实时告警行进入，带出设备与告警上下文；
 * 默认只抑制本条告警，可切换为整台设备，生效期默认从当前时刻起 7 天。
 */
import { computed, reactive, watch } from 'vue'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'
import FormDialog from '@/components/dialog/FormDialog.vue'
import type { AlarmRecord, AlarmSuppressPayload } from '@/types/alarm'

const DATETIME_FORMAT = 'YYYY-MM-DD HH:mm:ss'

const props = defineProps<{
  modelValue: boolean
  loading: boolean
  alarm: AlarmRecord | null
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  confirm: [payload: AlarmSuppressPayload]
}>()

const visible = computed({
  get: () => props.modelValue,
  set: (value: boolean) => emit('update:modelValue', value)
})

const form = reactive<{
  scope: 'ALARM' | 'DEVICE'
  suppressReason: string
  period: string[] | null
}>({
  scope: 'ALARM',
  suppressReason: '',
  period: []
})

watch(() => props.modelValue, (open) => {
  if (open) {
    resetForm()
  }
})

function resetForm(): void {
  form.scope = 'ALARM'
  form.suppressReason = ''
  form.period = [
    dayjs().format(DATETIME_FORMAT),
    dayjs().add(7, 'day').format(DATETIME_FORMAT)
  ]
}

function submit(): void {
  const alarm = props.alarm
  if (!alarm) {
    return
  }
  const reason = form.suppressReason.trim()
  const [start, end] = form.period ?? []
  if (!reason) {
    ElMessage.warning('请填写抑制原因')
    return
  }
  if (!start || !end) {
    ElMessage.warning('请选择生效期')
    return
  }
  if (!dayjs(end).isAfter(dayjs(start))) {
    ElMessage.warning('生效结束时间必须晚于开始时间')
    return
  }
  emit('confirm', {
    suppressReason: reason,
    effectiveStart: start,
    effectiveEnd: end,
    ...(form.scope === 'ALARM' ? { alarmId: alarm.id } : { deviceId: alarm.deviceId })
  })
}
</script>

<style scoped>
.alarm-suppress-form__content {
  color: var(--td-color-text-secondary);
  line-height: 1.6;
}

.alarm-suppress-form__period {
  width: 100%;
}
</style>
