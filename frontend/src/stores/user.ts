import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { getUserInfo, login as loginApi, logout as logoutApi } from '@/api/auth'
import { getToken, removeToken, setToken } from '@/utils/auth'
import type { LoginRequest, UserInfo } from '@/types/auth'

/**
 * 用户与令牌：登录、刷新用户信息、权限判断与退出。
 */
export const useUserStore = defineStore('user', () => {
  const token = ref<string>(getToken())
  const userInfo = ref<UserInfo | null>(null)

  const roles = computed(() => userInfo.value?.roles ?? [])
  const roleNames = computed(() => userInfo.value?.roleNames ?? [])
  const permissions = computed(() => userInfo.value?.permissions ?? [])
  const displayName = computed(() => userInfo.value?.realName || userInfo.value?.username || '未登录')

  function hasPermission(code: string): boolean {
    return permissions.value.includes(code)
  }

  function hasRole(code: string): boolean {
    return roles.value.includes(code)
  }

  async function login(payload: LoginRequest): Promise<void> {
    const result = await loginApi(payload)
    token.value = result.token
    userInfo.value = result.userInfo
    setToken(result.token)
  }

  async function fetchUserInfo(): Promise<UserInfo | null> {
    if (!token.value) {
      return null
    }
    const info = await getUserInfo()
    userInfo.value = info
    return info
  }

  function reset(): void {
    token.value = ''
    userInfo.value = null
    removeToken()
  }

  async function logout(): Promise<void> {
    try {
      if (token.value) {
        await logoutApi()
      }
    } catch {
      // 网络异常时仍完成本地会话清理，避免用户被困在已失效页面
    } finally {
      reset()
    }
  }

  return {
    token,
    userInfo,
    roles,
    roleNames,
    permissions,
    displayName,
    hasPermission,
    hasRole,
    login,
    fetchUserInfo,
    reset,
    logout
  }
})
