<template>
  <div class="app-shell">
    <AppHeader />
    <main class="app-shell__main">
      <router-view />
    </main>
  </div>
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted } from 'vue'
import AppHeader from '@/layouts/components/AppHeader.vue'
import { useAlarmStore } from '@/stores/alarm'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'

/** 铃铛计数的兜底轮询间隔；告警记录票接入实时推送后改为推送触发。 */
const ALARM_REFRESH_INTERVAL_MS = 60000

const appStore = useAppStore()
const alarmStore = useAlarmStore()
const userStore = useUserStore()

let alarmTimer: number | null = null

onMounted(() => {
  appStore.connectRealtime()
  if (!userStore.hasPermission('ops:alarm')) {
    return
  }
  void alarmStore.refreshUnprocessedCount()
  alarmTimer = window.setInterval(() => {
    void alarmStore.refreshUnprocessedCount()
  }, ALARM_REFRESH_INTERVAL_MS)
})

onBeforeUnmount(() => {
  if (alarmTimer !== null) {
    window.clearInterval(alarmTimer)
    alarmTimer = null
  }
  appStore.disconnectRealtime()
})
</script>

<style scoped>
.app-shell {
  min-height: 100vh;
  background: var(--td-color-bg);
}

.app-shell__main {
  min-height: calc(100vh - 56px);
  padding: 20px 24px 32px;
}
</style>
