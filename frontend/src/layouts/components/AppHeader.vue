<template>
  <header class="app-header">
    <div class="app-header__nav">
      <AppNav />
    </div>

    <div class="app-header__actions">
      <el-tooltip :content="realtimeTip" placement="bottom" :show-after="200">
        <div class="realtime-chip" :class="`realtime-chip--${appStore.realtimeStatus}`">
          <span class="realtime-chip__dot" aria-hidden="true"></span>
          <span>{{ realtimeText }}</span>
        </div>
      </el-tooltip>

      <el-tooltip v-if="canViewAlarm" :content="bellTip" placement="bottom">
        <el-badge
          :value="alarmStore.unprocessedCount"
          :max="99"
          :hidden="alarmStore.unprocessedCount === 0"
          class="app-header__bell"
        >
          <button
            type="button"
            class="icon-button"
            :class="{ 'icon-button--alert': alarmStore.unprocessedCount > 0 }"
            aria-label="告警记录"
            @click="goAlarm"
          >
            <el-icon><Bell /></el-icon>
          </button>
        </el-badge>
      </el-tooltip>

      <el-dropdown trigger="click" @command="handleLanguage">
        <button type="button" class="language-button">
          <span>中文</span>
          <el-icon><ArrowDown /></el-icon>
        </button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="zh-CN">
              <span class="language-option">
                <el-icon v-if="language === 'zh-CN'"><Check /></el-icon>
                <span>简体中文</span>
              </span>
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>

      <el-dropdown trigger="click" @command="handleUserCommand">
        <button type="button" class="user-button">
          <span class="user-button__avatar">{{ avatarText }}</span>
          <span class="user-button__name">{{ userStore.displayName }}</span>
          <el-icon class="user-button__chevron"><ArrowDown /></el-icon>
        </button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item disabled>
              {{ userStore.roleNames.join(' / ') || '未分配角色' }}
            </el-dropdown-item>
            <el-dropdown-item divided command="logout" :disabled="loggingOut">
              <el-icon><SwitchButton /></el-icon>
              退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowDown, Bell, Check, SwitchButton } from '@element-plus/icons-vue'
import AppNav from '@/layouts/components/AppNav.vue'
import { useLogout } from '@/composables/useLogout'
import { useAlarmStore } from '@/stores/alarm'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const appStore = useAppStore()
const alarmStore = useAlarmStore()
const { loggingOut, logout } = useLogout()

const language = ref<'zh-CN'>('zh-CN')

const canViewAlarm = computed(() => userStore.hasPermission('ops:alarm'))

const realtimeText = computed(() => {
  switch (appStore.realtimeStatus) {
    case 'connected':
      return '实时已连接'
    case 'connecting':
      return '实时连接中'
    case 'disconnected':
      return '实时已断开'
    default:
      return '实时未连接'
  }
})

const realtimeTip = computed(() => {
  if (!appStore.realtimeConnected) {
    return '实时通道未连接，正在自动重连'
  }
  if (!appStore.updatedAt) {
    return '实时通道已连接，正在等待模式状态推送'
  }
  return `运行模式：${appStore.runModeLabel} · 调节模式：${appStore.adjustModeLabel} · ${appStore.updatedAt}`
})

const bellTip = computed(() => (alarmStore.unprocessedCount > 0
  ? `${alarmStore.unprocessedCount} 条未处理告警`
  : '暂无未处理告警'))

const avatarText = computed(() => userStore.displayName.slice(0, 1))

function goAlarm(): void {
  void router.push('/ops/alarm')
}

function handleLanguage(command: string): void {
  if (command === 'zh-CN') {
    language.value = 'zh-CN'
  }
}

async function handleUserCommand(command: string): Promise<void> {
  if (command === 'logout') {
    await logout()
  }
}
</script>

<style scoped>
.app-header {
  position: sticky;
  top: 0;
  z-index: 20;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  height: 56px;
  padding: 0 20px;
  border-bottom: 1px solid var(--td-color-border);
  background: rgba(255, 255, 255, 0.96);
  backdrop-filter: blur(8px);
}

.app-header__nav {
  min-width: 0;
  overflow: hidden;
}

.app-header__actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: none;
}

.realtime-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 30px;
  padding: 0 10px;
  border: 1px solid var(--td-color-border-light);
  border-radius: 999px;
  background: #fafbfc;
  color: var(--td-color-text-tertiary);
  font-size: 12px;
  white-space: nowrap;
}

.realtime-chip__dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--td-color-text-tertiary);
}

.realtime-chip--connected {
  color: var(--td-color-text-secondary);
}

.realtime-chip--connected .realtime-chip__dot {
  background: var(--td-color-success);
  box-shadow: 0 0 0 3px rgba(23, 178, 106, 0.12);
}

.realtime-chip--connecting {
  color: var(--td-color-text-secondary);
}

.realtime-chip--connecting .realtime-chip__dot {
  background: var(--td-color-warning);
}

.realtime-chip--disconnected .realtime-chip__dot {
  background: var(--td-color-danger);
}

.icon-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  border: none;
  border-radius: 8px;
  background: transparent;
  color: var(--td-color-text-secondary);
  font-size: 18px;
  cursor: pointer;
  transition: color 0.15s ease, background-color 0.15s ease;
}

.icon-button:hover {
  color: var(--td-color-text);
  background: var(--td-color-border-light);
}

.icon-button--alert {
  color: var(--td-color-danger);
}

.app-header__bell {
  display: inline-flex;
}

.language-button {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 32px;
  padding: 0 10px;
  border: 1px solid var(--td-color-border);
  border-radius: 6px;
  background: #ffffff;
  color: var(--td-color-text-secondary);
  font-size: 13px;
  cursor: pointer;
}

.language-button:hover {
  color: var(--td-color-text);
  border-color: var(--td-color-text-tertiary);
}

.language-option {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.user-button {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  height: 36px;
  padding: 0 6px;
  border: none;
  border-radius: 8px;
  background: transparent;
  cursor: pointer;
}

.user-button:hover {
  background: var(--td-color-border-light);
}

.user-button__avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: var(--td-color-primary-light);
  color: var(--td-color-primary);
  font-size: 12px;
  font-weight: 700;
}

.user-button__name {
  font-size: 13px;
  color: var(--td-color-text);
}

.user-button__chevron {
  font-size: 11px;
  color: var(--td-color-text-tertiary);
}
</style>
