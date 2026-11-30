import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAlarmStore } from '@/stores/alarm'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'

/**
 * 退出登录：注销令牌、断开实时通道、清空告警摘要并回到登录页。
 * 顶部用户菜单与 403 页面共用，避免两处实现漂移。
 */
export function useLogout() {
  const router = useRouter()
  const userStore = useUserStore()
  const appStore = useAppStore()
  const alarmStore = useAlarmStore()
  const loggingOut = ref(false)

  async function logout(): Promise<void> {
    if (loggingOut.value) {
      return
    }
    loggingOut.value = true
    try {
      await userStore.logout()
      appStore.disconnectRealtime()
      alarmStore.reset()
      ElMessage.success('已退出登录')
      await router.replace('/login')
    } finally {
      loggingOut.value = false
    }
  }

  return { loggingOut, logout }
}
