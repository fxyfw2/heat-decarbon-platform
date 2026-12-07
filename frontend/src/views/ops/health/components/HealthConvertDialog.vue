<template>
  <FormDialog
    v-model="visible"
    title="转健康预警工单"
    width="620px"
    :loading="loading"
    confirm-text="创建工单"
    @confirm="submit"
  >
    <div v-if="record" class="health-convert__summary">
      <div class="health-convert__metrics">
        <span class="health-convert__metric">
          <em>设备</em>
          <strong>{{ record.deviceName }}</strong>
        </span>
        <span class="health-convert__metric">
          <em>健康分</em>
          <strong :style="{ color: bandColor(record.band) }">
            {{ formatHealthScore(record.healthScore) }}
          </strong>
        </span>
        <span class="health-convert__metric">
          <em>预警阈值</em>
          <strong>{{ record.lowScoreThreshold }}</strong>
        </span>
      </div>
      <p class="health-convert__desc">{{ record.degradation || record.suggestion }}</p>
    </div>

    <el-form label-width="100px" class="health-convert__form">
      <el-form-item label="负责人" required>
        <el-input
          v-model="form.assignee"
          maxlength="50"
          placeholder="例如：张伟"
          class="health-convert__control"
        />
      </el-form-item>
      <el-form-item label="优先级">
        <el-radio-group v-model="form.priority">
          <el-radio value="HIGH">高</el-radio>
          <el-radio value="NORMAL">中</el-radio>
          <el-radio value="LOW">低</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="要求完成时间">
        <el-date-picker
          v-model="form.deadline"
          type="datetime"
          value-format="YYYY-MM-DD HH:mm:ss"
          placeholder="选填，超时后在看板高亮"
          class="health-convert__control"
        />
      </el-form-item>
      <el-form-item label="备注">
        <el-input
          v-model="form.remark"
          type="textarea"
          :rows="2"
          maxlength="500"
          show-word-limit
          placeholder="选填，写入工单流转记录"
        />
      </el-form-item>
    </el-form>
  </FormDialog>
</template>

<script setup lang="ts">
/**
 * 健康预警转单弹窗：设备与健康分只读，负责人必填，优先级默认高；
 * 标题、描述与来源由服务端按最新评估生成，前端不提交评分。
 */
import { computed, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import FormDialog from '@/components/dialog/FormDialog.vue'
import { HEALTH_BAND_COLORS } from '@/config/health'
import { formatHealthScore } from '@/utils/health'
import type {
  HealthBandCode,
  HealthConvertPayload,
  HealthDeviceRecord
} from '@/types/health'

const props = defineProps<{
  modelValue: boolean
  loading: boolean
  record: HealthDeviceRecord | null
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  confirm: [payload: HealthConvertPayload]
}>()

const visible = computed({
  get: () => props.modelValue,
  set: (value: boolean) => emit('update:modelValue', value)
})

interface ConvertForm {
  assignee: string
  priority: HealthConvertPayload['priority']
  deadline: string | null
  remark: string
}

const form = reactive<ConvertForm>({
  assignee: '',
  priority: 'HIGH',
  deadline: null,
  remark: ''
})

watch(() => props.modelValue, (open) => {
  if (open) {
    resetForm()
  }
})

function resetForm(): void {
  form.assignee = ''
  form.priority = 'HIGH'
  form.deadline = null
  form.remark = ''
}

function bandColor(band: HealthBandCode): string {
  return HEALTH_BAND_COLORS[band] ?? '#f04438'
}

function submit(): void {
  const assignee = form.assignee.trim()
  if (!assignee) {
    ElMessage.warning('请填写负责人')
    return
  }
  emit('confirm', {
    assignee,
    priority: form.priority,
    deadline: form.deadline || null,
    remark: form.remark.trim() || undefined
  })
}
</script>

<style scoped>
.health-convert__summary {
  margin-bottom: 18px;
  padding: 14px 16px;
  border: 1px solid #ffd3d6;
  border-radius: var(--td-radius-sm);
  background: #fffafa;
}

.health-convert__metrics {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 28px;
}

.health-convert__metric {
  display: flex;
  align-items: baseline;
  gap: 6px;
  font-size: 13px;
}

.health-convert__metric em {
  font-style: normal;
  color: var(--td-color-text-tertiary);
}

.health-convert__metric strong {
  font-weight: 650;
  color: var(--td-color-text);
}

.health-convert__desc {
  margin-top: 8px;
  font-size: 13px;
  line-height: 1.7;
  color: var(--td-color-text-secondary);
}

.health-convert__control {
  width: 100%;
}
</style>
