<template>
  <a-layout-header class="header">
    <a-row :wrap="false">
      <!-- 左侧：Logo和标题 -->
      <a-col flex="200px">
        <RouterLink to="/">
          <div class="header-left">
            <img class="logo" src="@/assets/logo.png" alt="Logo" />
            <h1 class="site-title">李菜皮应用生成</h1>
          </div>
        </RouterLink>
      </a-col>
      <!-- 中间：导航菜单 -->
      <a-col flex="auto">
        <a-menu
          v-model:selectedKeys="selectedKeys"
          mode="horizontal"
          :items="menuItems"
          @click="handleHeaderMenuClick"
        />
      </a-col>
      <!-- 右侧：用户操作区域 -->
      <a-col>
        <div class="user-login-status">
          <div v-if="loginUserStore.loginUser.id">
            <!-- 1. 新增 a-dropdown 组件，默认触发方式就是 hover -->
            <a-dropdown>
              <a-space class="user-info-trigger">
                <a-avatar :src="loginUserStore.loginUser.userAvatar" />
                {{ loginUserStore.loginUser.userName ?? '无名' }}
              </a-space>
              <!-- 3. 悬浮弹出的菜单内容 -->
              <template #overlay>
                <a-menu @click="handleUserMenuClick">
                  <a-menu-item key="profile"> 我的主页 </a-menu-item>
                  <a-menu-item key="message"> 消息 </a-menu-item>
                  <a-menu-item
                    v-if="loginUserStore.loginUser.userRole === 'admin'"
                    key="userManage"
                  >
                    用户管理
                  </a-menu-item>
                  <a-menu-item @click="doLogout">
                    <LogoutOutlined key="logout">退出登录</LogoutOutlined>
                  </a-menu-item>
                  <!--                  <a-menu-item key="logout"> 退出登录 </a-menu-item>-->
                  <!-- 加一条分割线区分普通操作和注销 -->
                  <a-menu-divider />
                  <a-menu-item key="deregister" danger> 注销 </a-menu-item>
                </a-menu>
              </template>
            </a-dropdown>
          </div>

          <div v-else>
            <a-button type="primary" @click="goToLogin">登录</a-button>
            <a-button type="primary" @click="goToRegister">注册</a-button>
          </div>
        </div>
      </a-col>
    </a-row>
  </a-layout-header>
</template>

<script setup lang="ts">
import { computed, h, ref } from 'vue'
import { useRouter } from 'vue-router'
import { type MenuProps, message, Modal } from 'ant-design-vue'
import { deregisterUser, getCurrentUser, logout } from '@/api/userController.ts'
import { useLoginUserStore } from '@/stores/loginUser.ts'
import { LogoutOutlined } from '@ant-design/icons-vue'

const router = useRouter()
// 点击登录跳转登录页面
const goToLogin = () => {
  // 这里的 '/login' 是你在 router 里配置的 path
  router.push('/user/login')
}

const goToRegister = () => {
  router.push('/user/register')
}

// 当前选中菜单
const selectedKeys = ref<string[]>(['/'])
// 监听路由变化，更新当前选中菜单
router.afterEach((to, from, next) => {
  selectedKeys.value = [to.path]
})

// 菜单配置项
const originItems = [
  {
    key: '/',
    label: '首页',
    title: '首页',
  },
  {
    key: '/admin/usermanage',
    label: '用户管理',
    title: '用户管理',
  },
  {
    key: 'others',
    label: h('a', { href: 'https://www.codefather.cn', target: '_blank' }, '编程导航'),
    title: '编程导航',
  },
]

const filterMenu = (menus = [] as MenuProps['items']) => {
  return menus?.filter((menu) => {
    const menuKey = menu?.key as string
    if (menuKey.startsWith('/admin')) {
      const loginUser = loginUserStore.loginUser
      if (!loginUser || loginUser.userRole !== 'admin') {
        return false
      }
    }
    return true;
  })
}

// const menuItems = computed(() => filterMenu(originItems))   可以严谨一点,加上类型 写成下面的：
const menuItems = computed<MenuProps['items']>(() => filterMenu(originItems))

// 获取登录用户状态
const loginUserStore = useLoginUserStore()
console.log('loginUser:', loginUserStore.loginUser)

// 处理菜单点击
const handleHeaderMenuClick: MenuProps['onClick'] = (e) => {
  const key = e.key as string
  selectedKeys.value = [key]
  // 跳转到对应页面
  if (key.startsWith('/')) {
    router.push(key)
  }
}

const doLogout = async () => {
  const res = await logout()

  if (res.data.code === 0) {
    loginUserStore.setLoginUser({
      userName: '未登录',
    })
    message.success('退出登录成功')
    router.push('/user/login')
  } else {
    message.error(res.data.message + '退出登录失败！')
  }
}

// 处理菜单点击事件
const handleUserMenuClick = ({ key }: { key: string }) => {
  if (key === 'profile') {
    // 跳转到个人主页（假设路由是 /user/profile）
    router.push('/user/profile')
  } else if (key === 'message') {
    // 跳转到消息页
    router.push('/user/message')
  } else if (key === 'userManage') {
    router.push('/admin/usermanage') // 假设你的路由配置叫这个
  } else if (key === 'logout') {
    // 注销逻辑：弹窗确认 -> 清空状态 -> 跳转
    Modal.confirm({
      title: '确认退出',
      content: '您确定要退出登录吗？',
      okText: '确定',
      cancelText: '取消',
      async onOk() {
        try {
          // 1. 调用后端接口，销毁服务端的登录状态（Session 或 Token）
          await logout()
          message.success('退出成功')
        } catch (error) {
          // 就算后端接口报错（比如网络断开），前端也得继续执行注销逻辑
          console.error('调用登出接口失败:', error)
        } finally {
          // 2. 清空前端 Pinia 里的用户信息
          loginUserStore.setLoginUser({})

          // 3. 如果你把 Token 存在了 localStorage 里，也要记得手动删掉
          // localStorage.removeItem('token');

          // 4. 跳转回主页或登录页
          router.push('/')
        }
      },
    })
  } else if (key === 'deregister') {
    Modal.confirm({
      title: '确认注销',
      content: '注销后账号将不可用，您确定要注销吗？',
      okText: '确定',
      cancelText: '取消',
      async onOk() {
        try {
          await deregisterUser()
        } catch (error) {
          console.error('调用注销接口失败:', error)
        } finally {
          // 清空前端 Pinia 里的用户信息
          loginUserStore.setLoginUser({})
          router.push('/')
        }
      },
    })
  }
}
</script>

<style scoped>
.header {
  background: #fff;
  padding: 0 24px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo {
  height: 48px;
  width: 48px;
}

.site-title {
  margin: 0;
  font-size: 18px;
  color: #1890ff;
}

.ant-menu-horizontal {
  border-bottom: none !important;
}

/* 鼠标悬浮在头像和名字上时，变成小手 */
.user-info-trigger {
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

/* 鼠标悬浮时加个浅灰色背景，体验更好 */
.user-info-trigger:hover {
  background-color: rgba(0, 0, 0, 0.04);
}
</style>
