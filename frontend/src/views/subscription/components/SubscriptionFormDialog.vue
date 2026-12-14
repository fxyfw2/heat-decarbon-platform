<template>
  <el-dialog
    v-model="visible"
    :title="subscription ? '编辑订阅' : '新建订阅'"
    width="660px"
    :close-on-click-modal="false"
    class="subscription-dialog"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
      <el-form-item label="订阅名称" prop="subscriptionName">
        <el-input v-model="form.subscriptionName" maxlength="100" show-word-limit placeholder="例如：日报-运行总览" />
      </el-form-item>

      <el-form-item label="报表模板" prop="templateCode">
        <el-select v-model="form.templateCode" class="subscription-dialog__control">
          <el-option
            v-for="option in TEMPLATE_OPTIONS"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="发送周期" prop="periodType">
        <el-select v-model="form.periodType" class="subscription-dialog__control">
          <el-option
            v-for="option in PERIOD_OPTIONS"
            :key="option.value"
            :label="option.label"
            :value="option.value"
          />
        </el-select>
      </el-form-item>

      <el-form-item v-if="form.periodType === 'CRON'" label="Cron 表达式" prop="cronExpr">
        <el-input v-model="form.cronExpr" maxlength="64" placeholder="0 30 8 * * MON（秒 分 时 日 月 周）" />
      </el-form-item>

      <el-form-item v-else label="发送时间" prop="sendTime">
        <el-time-picker
          v-model="form.sendTime"
          format="HH:mm"
          value-format="HH:mm"
          placeholder="选择发送时间"
          :clearable="false"
          class="subscription-dialog__time"
        />
      </el-form-item>

      <el-form-item label="报表格式" prop="format">
        <el-radio-group v-model="form.format">
          <el-radio v-for="option in FORMAT_OPTIONS" :key="option.value" :value="option.value">
            {{ option.label }}
          </el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="启用" prop="enabled">
        <el-switch v-model="form.enabled" inline-prompt active-text="启用" inactive-text="停用" :width="58" />
      </el-form-item>

      <el-form-item label="接收人" prop="receivers">
        <div class="subscription-dialog__receivers">
          <div
            v-for="(_, index) in form.receivers"
            :key="index"
            class="subscription-dialog__receiver-row"
          >
            <el-input
              v-model="form.receivers[index]"
              maxlength="100"
              placeholder="name@example.com"
            />
            <el-button
              link
              type="danger"
              :disabled="form.receivers.length === 1"
              @click="removeReceiver(index)"
            >
              移除
            </el-button>
          </div>
          <el-button link type="primary" :disabled="form.receivers.length >= 50" @click="addReceiver">
            添加接收人
          </el-button>
        </div>
      </el-form-item>

      <el-form-item label="备注" prop="remark">
        <el-input
          v-model="form.remark"
          type="textarea"
          :rows="2"
          maxlength="255"
          show-word-limit
          placeholder="可选，例如：推送给运营与财务"
        />
      </el-form-item>
    </el-form>

    <p class="subscription-dialog__tip">
      PDF 格式以 HTML 正文投递（服务端不生成 PDF 文件）；Excel 格式在正文之外附加 xlsx 报表。
    </p>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="handleSubmit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
/**
 * 订阅新建 / 编辑弹窗：名称、模板、周期（含 Cron）、格式、启停、多人邮箱与备注。
 * 校验口径与后端 SubscriptionCommandServiceImpl#validate 一致：非自定义周期必填发送时刻，
 * 自定义周期必填合法 cron，接收人至少一人且邮箱格式合法。
 */
import { computed, nextTick, reactive, ref, watch } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { DEFAULT_SEND_TIME, FORMAT_OPTIONS, PERIOD_OPTIONS, TEMPLATE_OPTIONS } from '@/config/subscription'
import type {
  SubscriptionFormatCode,
  SubscriptionPeriodCode,
  SubscriptionPayload,
  SubscriptionRecord,
  SubscriptionTemplateCode
} from '@/types/subscription'

const EMAIL_PATTERN = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/

const props = defineProps<{
  modelValue: boolean
  subscription: SubscriptionRecord | null
  saving: boolean
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  submit: [payload: SubscriptionPayload]
}>()

interface FormState {
  subscriptionName: string
  templateCode: SubscriptionTemplateCode
  periodType: SubscriptionPeriodCode
  sendTime: string
  cronExpr: string
  format: SubscriptionFormatCode
  enabled: boolean
  receivers: string[]
  remark: string
}

const formRef = ref<FormInstance>()
const form = reactive<FormState>(createEmptyForm())

const visible = computed({
  get: () => props.modelValue,
  set: (value: boolean) => emit('update:modelValue', value)
})

const rules: FormRules = {
  subscriptionName: [
    { required: true, message: '请输入订阅名称', trigger: 'blur' },
    { max: 100, message: '订阅名称不能超过 100 个字符', trigger: 'blur' }
  ],
  templateCode: [{ required: true, message: '请选择报表模板', trigger: 'change' }],
  periodType: [{ required: true, message: '请选择发送周期', trigger: 'change' }],
  sendTime: [
    {
      validator: (_rule: unknown, value: unknown, callback: (error?: string | Error) => void) => {
        if (form.periodType !== 'CRON' && !value) {
          callback(new Error('请选择发送时间'))
          return
        }
        callback()
      },
      trigger: 'change'
    }
  ],
  cronExpr: [
    {
      validator: (_rule: unknown, value: unknown, callback: (error?: string | Error) => void) => {
        if (form.periodType === 'CRON' && !String(value ?? '').trim()) {
          callback(new Error('请输入 cron 表达式，例如 0 30 8 * * MON'))
          return
        }
        callback()
      },
      trigger: 'blur'
    }
  ],
  receivers: [
    {
      validator: (_rule: unknown, _value: unknown, callback: (error?: string | Error) => void) => {
        const receivers = normalizeReceivers()
        if (receivers.length === 0) {
          callback(new Error('请至少填写一个接收人邮箱'))
          return
        }
        const invalid = receivers.find((email) => !EMAIL_PATTERN.test(email))
        if (invalid) {
          callback(new Error(`邮箱格式不合法：${invalid}`))
          return
        }
        callback()
      },
      trigger: 'blur'
    }
  ]
}

watch(
  () => props.modelValue,
  (open) => {
    if (!open) {
      return
    }
    Object.assign(form, createEmptyForm())
    const record = props.subscription
    if (record) {
      form.subscriptionName = record.subscriptionName
      form.templateCode = record.templateCode
      form.periodType = record.periodType
      form.sendTime = record.sendTime ?? DEFAULT_SEND_TIME
      form.cronExpr = record.cronExpr ?? ''
      form.format = record.format
      form.enabled = record.enabled
      form.receivers = record.receivers.length > 0 ? [...record.receivers] : ['']
      form.remark = record.remark ?? ''
    }
    void nextTick(() => formRef.value?.clearValidate())
  }
)

function createEmptyForm(): FormState {
  return {
    subscriptionName: '',
    templateCode: 'OVERVIEW',
    periodType: 'DAILY',
    sendTime: DEFAULT_SEND_TIME,
    cronExpr: '',
    format: 'PDF',
    enabled: true,
    receivers: [''],
    remark: ''
  }
}

function normalizeReceivers(): string[] {
  return form.receivers.map((email) => email.trim()).filter((email) => email.length > 0)
}

function addReceiver(): void {
  if (form.receivers.length < 50) {
    form.receivers.push('')
  }
}

function removeReceiver(index: number): void {
  if (form.receivers.length > 1) {
    form.receivers.splice(index, 1)
  }
}

async function handleSubmit(): Promise<void> {
  if (!formRef.value) {
    return
  }
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  emit('submit', {
    subscriptionName: form.subscriptionName.trim(),
    templateCode: form.templateCode,
    periodType: form.periodType,
    cronExpr: form.periodType === 'CRON' ? form.cronExpr.trim() : null,
    sendTime: form.periodType === 'CRON' ? null : form.sendTime,
    format: form.format,
    enabled: form.enabled,
    receivers: normalizeReceivers(),
    remark: form.remark.trim() ? form.remark.trim() : null
  })
}
</script>

<style scoped>
.subscription-dialog__control {
  width: 260px;
}

.subscription-dialog__time {
  width: 168px;
}

.subscription-dialog__receivers {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
}

.subscription-dialog__receiver-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.subscription-dialog__tip {
  margin: 4px 0 0;
  font-size: 12px;
  line-height: 1.6;
  color: var(--td-color-text-tertiary);
}
</style>
