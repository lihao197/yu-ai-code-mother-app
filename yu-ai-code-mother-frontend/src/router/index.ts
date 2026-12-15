import { createRouter, createWebHistory } from 'vue-router'
import BasicLayout from '@/layouts/BasicLayout.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/', // 需要外壳的业务页面都放这里
      component: BasicLayout,
      children: [
        {
          path: '',
          name: 'home',
          component: () => import('@/pages/HomePage.vue'),
          meta: {
            title: '首页',
            fluid: true,
          },
        },
        {
          path: 'app/:id',
          name: 'appChat',
          component: () => import('@/pages/app/AppChatPage.vue'),
          meta: {
            title: '应用生成',
            fluid: true,
            hideFooter: true,
          },
        },
        {
          path: 'app/edit/:id',
          name: 'appEdit',
          component: () => import('@/pages/app/AppEditPage.vue'),
          meta: {
            title: '编辑应用',
            requiresAuth: true,
          },
        },
        {
          path: 'admin/appmanage',
          name: '应用管理',
          component: () => import('@/pages/admin/appManagePage/AppManagePage.vue'),
          meta: {
            title: '应用管理',
            requiresAdmin: true,
          },
        },
        {
          path: 'admin/app/edit/:id',
          name: 'adminAppEdit',
          component: () => import('@/pages/app/AppEditPage.vue'),
          meta: {
            title: '管理员编辑应用',
            requiresAdmin: true,
          },
        },
        {
          path: 'admin/usermanage',
          name: '用户管理',
          component: () => import('@/pages/admin/userManagePage/UserManagePage.vue'),
          meta: {
            title: '用户管理',
            requiresAdmin: true,
          },
        },
        // 以后有其他业务页面，继续加在这里 user/manage
      ],
    },
    {
      path: '/user/login', // 独立的页面（不需要外壳）
      name: '用户登录',
      component: () => import('@/pages/user/UserLoginPage.vue'),
      meta: {
        title: '用户登录',
      },
    },
    {
      path: '/user/register',
      name: '用户注册',
      component: () => import('@/pages/user/UserRegisterPage.vue'),
      meta: {
        title: '用户注册',
      },
    },
  ],
})

export default router
