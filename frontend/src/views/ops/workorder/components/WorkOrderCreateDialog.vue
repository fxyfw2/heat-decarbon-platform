<template>
  <FormDialog
    v-model="visible"
    title="新增维保工单"
    width="620px"
    :loading="loading"
    confirm-text="创建工单"
    @confirm="submit"
  >
    <el-form label-width="100px" class="workorder-create-form">
      <el-form-item label="设备" required>
        <el-select
          v-model="form.deviceId"
          filterable
          placeholder="请选择设备"
          class="workorder-create-form__control"
          @change="handleDeviceChange"
        >
          <el-option
            v-for="device in devices"
            :key="device.id"
            :label="device.name"
            :value="device.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="工单标题" required>
        <el-input
          v-model="form.title"
          maxlength="100"
          show-word-limit
          placeholder="例如：高温热泵机组 换热器清洗"
        />
      </el-form-item>
      <el-form-item label="故障/维保描述" required>
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="3"
          maxlength="1000"
          show-word-limit
          placeholder="描述故障现象或维保内容，便于负责人判断"
        />
      </el-form-item>
      <el-form-item label="优先级">
        <el-radio-group v-model="form.priority">
          <el-radio value="HIGH">高</el-radio>
          <el-radio value="NORMAL">中</el-radio>
          <el-radio value="LOW">低</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="负责人" required>
        <el-input
          v-model="form.assignee"
          maxlength="50"
          placeholder="例如：张伟"
          class="workorder-create-form__control"
        />
      </el-form-item>
      <el-form-item label="要求完成时间">
        <el-date-picker
          v-model="form.deadline"
          type="datetime"
          value-format="YYYY-MM-DD HH:mm:ss"
          placeholder="选填，超时后在看板高亮"
          class="workorder-create-form__control"
        />
      </el-form-item>
    </el-form>
  </FormDialog>
</template>

<script setup lang="ts">
/**
 * 手动建单弹窗：设备来自设备台账，来源固定为手动，初始状态由服务端置为待接单。
 * 选择设备后若标题为空，自动带出“设备名 + 维保工单”作为默认标题。
 */
import { computed, reactive, watch } from 'vue'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'
import FormDialog from '@/components/dialog/FormDialog.vue'
import type { DeviceOption } from '@/types/device'
import type {
  WorkOrderCreatePayload,
  WorkOrderPriorityCode
} from '@/types/workorder'

const props = defineProps<{
  modelValue: boolean
  loading: boolean
  devices: DeviceOption[]
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  confirm: [payload: WorkOrderCreatePayload]
}>()

const visible = computed({
  get: () => props.modelValue,
  set: (value: boolean) => emit('update:modelValue', value)
})

const form = reactive<{
  deviceId: number | null
  title: string
  description: string
  priority: WorkOrderPriorityCode
  assignee: string
  deadline: string | null
}>({
  deviceId: null,
  title: '',
  description: '',
  priority: 'NORMAL',
  assignee: '',
  deadline: null
})

watch(() => props.modelValue, (open) => {
  if (open) {
    resetForm()
  }
})

function resetForm(): void {
  form.deviceId = null
  form.title = ''
  form.description = ''
  form.priority = 'NORMAL'
  form.assignee = ''
  form.deadline = null
}

function handleDeviceChange(value: number): void {
  const device = props.devices.find((item) => item.id === value)
  if (device && !form.title.trim()) {
    form.title = `${device.name} 维保工单`
  }
}

function submit(): void {
  const title = form.title.trim()
  const description = form.description.trim()
  const assignee = form.assignee.trim()
  if (form.deviceId === null) {
    ElMessage.warning('请选择设备')
    return
  }
  if (!title) {
    ElMessage.warning('请填写工单标题')
    return
  }
  if (!description) {
    ElMessage.warning('请填写故障或维保描述')
    return
  }
  if (!assignee) {
    ElMessage.warning('请填写负责人')
    return
  }
  if (form.deadline && !dayjs(form.deadline).isAfter(dayjs())) {
    ElMessage.warning('要求完成时间必须晚于当前时间')
    return
  }
  emit('confirm', {
    deviceId: form.deviceId,
    title,
    description,
    assignee,
    priority: form.priority,
    ...(form.deadline ? { deadline: form.deadline } : {})
  })
}
</script>

<style scoped>
.workorder-create-form__control {
  width: 100%;
}
</style>
