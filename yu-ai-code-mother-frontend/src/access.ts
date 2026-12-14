import { useLoginUserStore } from '@/stores/loginUser'
import { message } from 'ant-design-vue'
import router from '@/router'

// 是否为首次获取登录用户
let firstFetchLoginUser = true

/**
 * 全局权限校验
 */
router.beforeEach(async (to, from, next) => {
  const loginUserStore = useLoginUserStore()
  let loginUser = loginUserStore.loginUser
  // 确保页面刷新，首次加载时，能够等后端返回用户信息后再校验权限
  if (firstFetchLoginUser) {
    await loginUserStore.fetchLoginUser()
    loginUser = loginUserStore.loginUser
    firstFetchLoginUser = false
  }
  const toUrl = to.fullPath
  const requiresAuth = Boolean(to.meta.requiresAuth)
  const requiresAdmin = Boolean(to.meta.requiresAdmin) || toUrl.startsWith('/admin')

  if ((requiresAuth || requiresAdmin) && !loginUser?.id) {
    message.warning('请先登录')
    next(`/user/login?redirect=${encodeURIComponent(to.fullPath)}`)
    return
  }

  if (requiresAdmin) {
    if (!loginUser || loginUser.userRole !== 'admin') {
      message.error('没有权限')
      next('/')
      return
    }
  }
  next()
})

router.afterEach((to) => {
  const title = typeof to.meta.title === 'string' ? `${to.meta.title} - 菜P应用生成` : '菜P应用生成'
  document.title = title
})
