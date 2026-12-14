<template>
  <div id="userLoginPage">
    <div style="max-width: 320px; margin: 100px auto; position: relative">
      <!-- 1. 全屏遮罩层：点击遮罩层本身也可以关闭页面 -->
      <div class="login-overlay" @click.self="handleClose">
        <!-- 2. 居中的登录卡片（限制尺寸） -->
        <div class="login-card">
          <h2 class="title">菜P应用生成-用户登录</h2>
          <div class="desc">不写一行代码，生成完整应用</div>
          <!-- 2. 关闭按钮组件 -->
          <a-button type="text" shape="circle" class="close-btn" @click="handleClose">×</a-button>

          <a-form
            :model="formState"
            name="basic"
            layout="vertical"
            style="max-width: 320px; margin: 100px auto"
            autocomplete="off"
            @finish="handleSubmit"
          >
            <!--    :label-col="{ span: 8 }"
            :wrapper-col="{ span: 16 }"-->
            <a-form-item
              label="用户账号"
              name="account"
              :rules="[{ required: true, message: 'Please input your account!' }]"
            >
              <a-input v-model:value="formState.account" placeholder="Please input your account!" />
            </a-form-item>

            <a-form-item
              label="密码"
              name="password"
              :rules="[{ required: true, message: 'Please input your password!' }
              ,{min:8, message: '密码至少8位'}]"
            >
              <a-input-password
                v-model:value="formState.password"
                placeholder="Please input your password!"
              />
            </a-form-item>
            <div class="tips">
              没有账号？
              <RouterLink to="/user/register">去注册</RouterLink>
            </div>

            <a-form-item>
              <a-button
                type="primary"
                html-type="submit"
                style="width: 100%"
                :loading="loading"
              >
                登录
              </a-button>
            </a-form-item>
          </a-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { login } from '@/api/userController.ts'
import { useLoginUserStore } from '@/stores/loginUser.ts'

interface FormState {
  account: string
  password: string
  remember: boolean
}

const loading = ref(false) // 控制按钮加载状态，防止重复点击
const loginUserStore = useLoginUserStore()
const router = useRouter()
const route = useRoute()

const formState = reactive<FormState>({
  account: '',
  password: '',
  remember: true,
})
const handleSubmit = async (values: any) => {
  loading.value = true
  try {
    // 调用后端的登录接口（请替换为你实际的接口地址）
    const res = await login({
      userAccount: values.account,
      userPassword: values.password,
    })

    // 假设后端返回 code 为 0 代表成功
    if (res.data.code === 0 && res.data.data) {
      message.success('登录成功！')
      loginUserStore.setLoginUser(res.data.data)

      // 3. 登录成功，跳转到主页面
      const redirect =
        typeof route.query.redirect === 'string' &&
        route.query.redirect.startsWith('/') &&
        !route.query.redirect.startsWith('//')
          ? route.query.redirect
          : '/'
      router.replace(redirect)
    } else {
      // 登录失败，留在当前页，弹出错误提示
      message.error(res.data.message || '登录失败，请检查账号密码')
    }
  } catch (error) {
    message.error('网络请求失败，请稍后再试')
  } finally {
    loading.value = false
  }
}
// 4. 关闭按钮逻辑
const handleClose = () => {
  // 关闭通常是返回上一页，或者跳回主页。如果是从主页点进来的，返回主页
  router.push('/')
  // 如果你想直接关掉浏览器窗口，可以使用 window.close()（但浏览器通常限制只允许关闭脚本自己打开的窗口）
}

</script>

<style scoped>
#userLoginPage {
  max-width: 320px;
  margin: 0 auto;
}

.title{
  text-align: center;
  margin-bottom: 16px;
}

.desc{
  text-align: center;
  color: #bbb;
}

.tips{
  text-align: right;
  font-size: 13px;
  color: #888;
  margin-bottom: 16px;
}

/* 4. 将按钮绝对定位到登录框的右上角 */
.close-btn {
  position: absolute; /* 绝对定位，相对于 .login-card 定位 */
  top: 15px; /* 距离卡片顶部 15px */
  right: 15px; /* 距离卡片右侧 15px */
  color: #999;
  font-size: 16px;
}

/* 鼠标悬浮时加深颜色，提升体验 */
.close-btn:hover {
  color: #333;
  background-color: #f0f0f0;
}
/* 2. 登录卡片：白底、圆角、阴影、限制尺寸 */
.login-card {
  position: relative; /* 🔥 关键：给内部的关闭按钮提供定位参照物 */
  width: 400px; /* 限制宽度 */
  background-color: #ffffff;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}
.login-overlay {
  position: fixed; /* 固定定位，不受外层滚动影响 */
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background-color: rgba(0, 0, 0, 0.45); /* 类似 Modal 的遮罩颜色 */
  display: flex;
  justify-content: center; /* 水平居中 */
  align-items: center; /* 垂直居中 */
  z-index: 1000; /* 确保层级在最上面 */
}
</style>
