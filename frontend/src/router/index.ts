import { createRouter, createWebHistory } from 'vue-router'
import { APP_NAME } from '@/config'
import DefaultLayout from '@/layouts/DefaultLayout.vue'
import { PAGE_ROUTES } from '@/router/pages'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/login/LoginView.vue'),
      meta: { title: '登录', public: true }
    },
    {
      path: '/',
      component: DefaultLayout,
      redirect: '/overview',
      children: PAGE_ROUTES
    },
    // 模块父路径与 sys_permission.route_path 对齐，直接输入时进入该模块首页
    { path: '/settlement', redirect: '/settlement/query' },
    { path: '/analysis', redirect: '/analysis/sharing' },
    { path: '/strategy', redirect: '/strategy/dispatch' },
    { path: '/ops', redirect: '/ops/alarm' },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/404'
    }
  ],
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach(async (to) => {
  document.title = to.meta.title ? `${to.meta.title} - ${APP_NAME}` : APP_NAME
  const userStore = useUserStore()

  if (to.meta.public) {
    if (to.path === '/login' && userStore.token) {
      return { path: '/overview' }
    }
    return true
  }

  if (!userStore.token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  if (!userStore.userInfo) {
    try {
      await userStore.fetchUserInfo()
    } catch {
      userStore.reset()
      return { path: '/login', query: { redirect: to.fullPath } }
    }
  }

  const permission = to.meta.permission
  if (permission && !userStore.hasPermission(permission)) {
    return { path: '/403', query: { from: to.fullPath } }
  }

  return true
})

export default router
