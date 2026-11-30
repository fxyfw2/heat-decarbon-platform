<template>
  <div class="login-page">
    <div class="login-page__grid" aria-hidden="true"></div>

    <section class="brand-panel">
      <header class="brand-panel__header">
        <AppBrand theme="dark" />
        <span class="brand-panel__badge">{{ APP_VERSION }}</span>
      </header>

      <div class="brand-panel__content">
        <p class="brand-panel__eyebrow">INDUSTRIAL HEAT DECARBONIZATION</p>
        <h1>让每一度热<br />都有碳足迹的答案</h1>
        <p class="brand-panel__desc">
          面向工业蒸汽与高温热水系统的运行监视、优化调度、节能收益结算与设备运维一体化平台。
        </p>

        <ul class="brand-panel__features">
          <li v-for="feature in features" :key="feature.title">
            <span class="feature-index">{{ feature.index }}</span>
            <div>
              <strong>{{ feature.title }}</strong>
              <span>{{ feature.desc }}</span>
            </div>
          </li>
        </ul>
      </div>

      <footer class="brand-panel__footer">
        <span>立柏森（盐城工厂 H 区）热力能源项目</span>
        <span>EMC 合同能源管理</span>
      </footer>
    </section>

    <section class="form-panel">
      <div class="form-panel__inner">
        <div class="form-panel__header">
          <span class="form-panel__tag">SIGN IN</span>
          <h2>登录控制台</h2>
          <p>请使用项目分配的账号进入系统</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          size="large"
          class="login-form"
          @submit.prevent="handleSubmit"
        >
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              clearable
              autocomplete="username"
              :prefix-icon="User"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              show-password
              autocomplete="current-password"
              :prefix-icon="Lock"
            />
          </el-form-item>
          <el-button
            type="primary"
            class="login-form__submit"
            native-type="submit"
            :loading="loading"
          >
            登 录
          </el-button>
        </el-form>

        <div class="demo-accounts">
          <div class="demo-accounts__head">
            <span>演示账号</span>
            <em>口令统一为 123456</em>
          </div>
          <div class="demo-accounts__grid">
            <button
              v-for="account in demoAccounts"
              :key="account.username"
              type="button"
              class="demo-account"
              @click="fillAccount(account.username)"
            >
              <strong>{{ account.name }}</strong>
              <span>{{ account.username }}</span>
            </button>
          </div>
        </div>

        <p class="form-panel__copyright">© 2026 工业热力脱碳数智化控制软件 · {{ APP_VERSION }}</p>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'
import AppBrand from '@/components/brand/AppBrand.vue'
import { APP_VERSION } from '@/config'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { max: 50, message: '用户名长度不能超过 50 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度需在 6-32 个字符之间', trigger: 'blur' }
  ]
}

const features = [
  { index: '01', title: '运行一屏可视', desc: '3D 组态与实时测点，掌握热源、蓄热与管网状态' },
  { index: '02', title: '策略自动生成', desc: '基于分时电价与负荷预测，输出次日调度建议' },
  { index: '03', title: '收益精准核算', desc: '热泵、电锅炉、管网三系统分时结算与 EMC 分成' }
]

const demoAccounts = [
  { name: '系统管理员', username: 'admin' },
  { name: '运行值长', username: 'zhizhang' },
  { name: '运维工程师', username: 'yunwei' },
  { name: '访客', username: 'guest' }
]

function fillAccount(username: string): void {
  form.username = username
  form.password = '123456'
  formRef.value?.clearValidate()
}

async function handleSubmit(): Promise<void> {
  if (!formRef.value || loading.value) {
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }

  loading.value = true
  try {
    await userStore.login({ username: form.username.trim(), password: form.password })
    ElMessage.success('登录成功')
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/overview'
    await router.replace(redirect)
  } catch {
    // 失败提示由请求拦截器统一给出，此处仅结束加载态
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  position: relative;
  display: grid;
  grid-template-columns: minmax(0, 1.32fr) minmax(460px, 0.68fr);
  min-height: 100vh;
  background: var(--td-color-bg-dark);
  overflow: hidden;
}

.login-page__grid {
  position: absolute;
  inset: 0;
  z-index: 1;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.035) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.035) 1px, transparent 1px);
  background-size: 56px 56px;
  mask-image: radial-gradient(circle at 28% 42%, #000 0%, transparent 72%);
  pointer-events: none;
}

.brand-panel {
  position: relative;
  z-index: 2;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 46px 64px 34px;
  color: #fff;
  background:
    radial-gradient(circle at 18% 18%, rgba(47, 107, 255, 0.32), transparent 54%),
    radial-gradient(circle at 86% 82%, rgba(23, 178, 106, 0.16), transparent 52%),
    linear-gradient(145deg, #0d1730 0%, #0b1220 58%, #08101c 100%);
  overflow: hidden;
}

.brand-panel::before {
  content: '';
  position: absolute;
  top: 12%;
  right: -220px;
  width: 640px;
  height: 640px;
  border: 1px solid rgba(126, 162, 255, 0.12);
  border-radius: 50%;
  box-shadow:
    0 0 0 80px rgba(126, 162, 255, 0.03),
    0 0 0 160px rgba(126, 162, 255, 0.018);
  pointer-events: none;
}

.brand-panel::after {
  content: '';
  position: absolute;
  right: -90px;
  bottom: -140px;
  width: 440px;
  height: 440px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(23, 178, 106, 0.22), transparent 66%);
  filter: blur(12px);
  pointer-events: none;
}

.brand-panel__header,
.brand-panel__content,
.brand-panel__footer {
  position: relative;
  z-index: 1;
}

.brand-panel__header {
  display: flex;
  align-items: center;
  gap: 18px;
}

.brand-panel__badge {
  padding: 4px 10px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 999px;
  font-size: 11px;
  letter-spacing: 0.12em;
  color: rgba(255, 255, 255, 0.68);
}

.brand-panel__content {
  max-width: 640px;
  padding: 36px 0;
}

.brand-panel__eyebrow {
  margin-bottom: 22px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.3em;
  color: #7ea2ff;
}

.brand-panel__content h1 {
  font-size: clamp(40px, 3.3vw, 60px);
  font-weight: 650;
  line-height: 1.18;
  letter-spacing: -0.015em;
}

.brand-panel__desc {
  max-width: 520px;
  margin-top: 24px;
  font-size: 15px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.58);
}

.brand-panel__features {
  display: grid;
  gap: 22px;
  max-width: 540px;
  margin-top: 46px;
}

.brand-panel__features li {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.feature-index {
  display: grid;
  width: 30px;
  height: 30px;
  flex: none;
  place-items: center;
  border: 1px solid rgba(126, 162, 255, 0.34);
  border-radius: 50%;
  font-size: 11px;
  font-weight: 600;
  color: #7ea2ff;
}

.brand-panel__features strong {
  display: block;
  margin-bottom: 4px;
  font-size: 15px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.92);
}

.brand-panel__features div span {
  font-size: 13px;
  line-height: 1.6;
  color: rgba(255, 255, 255, 0.48);
}

.brand-panel__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding-top: 22px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  font-size: 12px;
  letter-spacing: 0.04em;
  color: rgba(255, 255, 255, 0.38);
}

.form-panel {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px;
  background: var(--td-color-bg-card);
}

.form-panel__inner {
  width: 100%;
  max-width: 392px;
}

.form-panel__tag {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.28em;
  color: var(--td-color-primary);
}

.form-panel__header h2 {
  margin-top: 12px;
  font-size: 32px;
  font-weight: 650;
  letter-spacing: 0.01em;
  color: var(--td-color-text);
}

.form-panel__header p {
  margin-top: 10px;
  font-size: 14px;
  color: var(--td-color-text-secondary);
}

.login-form {
  margin-top: 36px;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.login-form :deep(.el-input__wrapper) {
  height: 46px;
  padding: 0 14px;
  border-radius: 8px;
  background: #f9fafb;
  box-shadow: 0 0 0 1px var(--td-color-border) inset;
  transition: box-shadow 0.2s ease, background 0.2s ease;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  background: #fff;
  box-shadow:
    0 0 0 1px var(--td-color-primary) inset,
    0 6px 18px rgba(47, 107, 255, 0.12);
}

.login-form :deep(.el-input__inner) {
  font-size: 14px;
}

.login-form__submit {
  width: 100%;
  height: 46px;
  margin-top: 6px;
  border: none;
  border-radius: 8px;
  background: linear-gradient(135deg, #2f6bff 0%, #1f4fd6 100%);
  box-shadow: 0 12px 24px rgba(47, 107, 255, 0.24);
  font-size: 15px;
  letter-spacing: 0.18em;
}

.login-form__submit:hover {
  background: linear-gradient(135deg, #3b76ff 0%, #2a5ae6 100%);
}

.demo-accounts {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px dashed var(--td-color-border);
}

.demo-accounts__head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 12px;
}

.demo-accounts__head span {
  font-size: 13px;
  font-weight: 600;
  color: var(--td-color-text-secondary);
}

.demo-accounts__head em {
  font-size: 12px;
  font-style: normal;
  color: var(--td-color-text-tertiary);
}

.demo-accounts__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.demo-account {
  padding: 10px 12px;
  border: 1px solid var(--td-color-border);
  border-radius: 8px;
  background: #fff;
  text-align: left;
  cursor: pointer;
  transition: border-color 0.18s ease, background 0.18s ease;
}

.demo-account:hover {
  border-color: var(--td-color-primary);
  background: var(--td-color-primary-light);
}

.demo-account strong {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: var(--td-color-text);
}

.demo-account span {
  display: block;
  margin-top: 2px;
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.form-panel__copyright {
  margin-top: 36px;
  font-size: 12px;
  text-align: center;
  color: var(--td-color-text-tertiary);
}
</style>
