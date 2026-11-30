<template>
  <div class="shell">
    <header class="shell__header">
      <AppBrand compact />
      <div class="shell__user">
        <span class="shell__user-name">{{ userStore.displayName }}</span>
        <el-tag v-if="userStore.roleNames.length" size="small" effect="plain">
          {{ userStore.roleNames.join(' / ') }}
        </el-tag>
        <el-button text type="primary" @click="handleLogout">退出登录</el-button>
      </div>
    </header>

    <main class="shell__main">
      <section class="welcome">
        <span class="welcome__eyebrow">AUTHENTICATION READY</span>
        <h1>登录链路已打通</h1>
        <p>
          当前是工程骨架占位页。全局导航壳与 14 个业务页面将在后续交付中接入；本页用于验证令牌持久化、
          请求拦截与当前用户接口是否闭环。
        </p>

        <dl class="welcome__meta">
          <div>
            <dt>账号</dt>
            <dd>{{ userStore.userInfo?.username || '—' }}</dd>
          </div>
          <div>
            <dt>角色</dt>
            <dd>{{ userStore.roleNames.join(' / ') || '—' }}</dd>
          </div>
          <div>
            <dt>权限码</dt>
            <dd>{{ userStore.permissions.length }} 项</dd>
          </div>
        </dl>

        <div class="welcome__actions">
          <el-button type="primary" @click="handleLogout">退出登录</el-button>
          <span>刷新页面后仍保持登录状态</span>
        </div>
      </section>

      <section class="permissions">
        <div class="permissions__head">
          <h2>当前账号权限</h2>
          <span>{{ userStore.permissions.length }} 项</span>
        </div>
        <div v-if="userStore.permissions.length" class="permissions__tags">
          <el-tag v-for="code in userStore.permissions" :key="code" size="small" effect="plain">
            {{ code }}
          </el-tag>
        </div>
        <el-empty v-else description="该账号暂未分配权限" :image-size="72" />
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppBrand from '@/components/brand/AppBrand.vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

async function handleLogout(): Promise<void> {
  await userStore.logout()
  ElMessage.success('已退出登录')
  await router.replace('/login')
}
</script>

<style scoped>
.shell {
  min-height: 100vh;
  background:
    radial-gradient(circle at 12% 0%, rgba(47, 107, 255, 0.07), transparent 42%),
    var(--td-color-bg);
}

.shell__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 68px;
  padding: 0 32px;
  border-bottom: 1px solid var(--td-color-border);
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(8px);
}

.shell__user {
  display: flex;
  align-items: center;
  gap: 12px;
}

.shell__user-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--td-color-text);
}

.shell__main {
  display: grid;
  gap: 24px;
  max-width: 1080px;
  margin: 0 auto;
  padding: 48px 32px 72px;
}

.welcome,
.permissions {
  padding: 36px 40px;
  border: 1px solid var(--td-color-border);
  border-radius: var(--td-radius-lg);
  background: var(--td-color-bg-card);
  box-shadow: var(--td-shadow-card);
}

.welcome {
  border-top: 3px solid var(--td-color-primary);
}

.welcome__eyebrow {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.28em;
  color: var(--td-color-primary);
}

.welcome h1 {
  margin-top: 14px;
  font-size: 30px;
  font-weight: 650;
  letter-spacing: 0.01em;
  color: var(--td-color-text);
}

.welcome > p {
  max-width: 760px;
  margin-top: 14px;
  font-size: 14px;
  line-height: 1.8;
  color: var(--td-color-text-secondary);
}

.welcome__meta {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  margin: 30px 0 0;
}

.welcome__meta div {
  padding: 16px 18px;
  border: 1px solid var(--td-color-border-light);
  border-radius: var(--td-radius-md);
  background: #fafbfc;
}

.welcome__meta dt {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.welcome__meta dd {
  margin: 6px 0 0;
  font-size: 16px;
  font-weight: 600;
  color: var(--td-color-text);
  word-break: break-all;
}

.welcome__actions {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-top: 32px;
}

.welcome__actions span {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.permissions__head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.permissions__head h2 {
  font-size: 17px;
  font-weight: 650;
  color: var(--td-color-text);
}

.permissions__head span {
  font-size: 12px;
  color: var(--td-color-text-tertiary);
}

.permissions__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
</style>
