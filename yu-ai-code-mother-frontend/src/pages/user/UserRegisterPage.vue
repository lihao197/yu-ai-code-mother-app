<template>
  <div class="register-container">
    <div class="register-card">
      <h2 class="register-title">注册账号</h2>

      <a-form
        :model="formState"
        :rules="rules"
        layout="vertical"
        @finish="onFinish"
        autocomplete="off"
      >
        <a-form-item label="用户账号" name="userAccount">
          <a-input
            v-model:value="formState.userAccount"
            placeholder="请输入账号（至少4位）"
            size="large"
          />
        </a-form-item>

        <a-form-item label="密码" name="userPassword">
          <a-input-password
            v-model:value="formState.userPassword"
            placeholder="请输入密码（至少8位）"
            size="large"
          />
        </a-form-item>

        <a-form-item label="确认密码" name="checkPassword">
          <a-input-password
            v-model:value="formState.checkPassword"
            placeholder="请再次输入密码"
            size="large"
          />
        </a-form-item>

        <a-form-item label="用户名" name="userName">
          <a-input v-model:value="formState.userName" placeholder="请输入您的昵称" size="large" />
        </a-form-item>

        <a-form-item style="margin-top: 30px">
          <a-button type="primary" html-type="submit" size="large" block :loading="loading">
            注 册
          </a-button>
        </a-form-item>
      </a-form>

      <div class="footer-links">已有账号？<a @click="goToLogin">去登录</a></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import type { Rule } from 'ant-design-vue/es/form'
import { register } from '@/api/userController.ts'

const router = useRouter()
const loading = ref(false)

const formState = reactive<API.UserRegisterRequest>({
  userAccount: '',
  userPassword: '',
  checkPassword: '',
  userName: '',
})

// 自定义校验规则：确认密码必须与密码一致
const validateCheckPassword = async (_rule: Rule, value: string) => {
  if (value === '') {
    return Promise.reject('请再次输入密码')
  } else if (value !== formState.userPassword) {
    return Promise.reject('两次输入的密码不一致')
  } else {
    return Promise.resolve()
  }
}

// 表单校验规则配置
const rules: Record<string, Rule[]> = {
  userAccount: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 4, message: '账号长度不能少于4位', trigger: 'blur' },
  ],
  userPassword: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 8, message: '密码长度不能少于8位', trigger: 'blur' },
  ],
  checkPassword: [{ required: true, validator: validateCheckPassword, trigger: 'blur' }],
  userName: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
}

const onFinish = async (values: API.UserRegisterRequest) => {
  loading.value = true
  try {
    const res = await register({
      userAccount: values.userAccount,
      userPassword: values.userPassword,
      checkPassword: values.checkPassword,
      userName: values.userName,
    })

    if (res.data.code === 0) {
      message.success('注册成功！即将前往登录页面...')

      setTimeout(() => {
        router.push('/user/login')
      }, 1500)
    } else {
      message.error(res.data.message || '注册失败，请稍后再试')
    }
  } catch (error) {
    message.error(error instanceof Error ? error.message : '网络异常，注册失败')
  } finally {
    loading.value = false
  }
}

const goToLogin = () => {
  router.push('/user/login')
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f0f2f5; /* 背景色 */
  padding: 40px 0; /* 顶部留点空隙，防止小屏幕溢出 */
}

.register-card {
  width: 450px;
  background-color: #fff;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.register-title {
  text-align: center;
  margin-bottom: 30px;
  font-size: 24px;
  font-weight: 600;
  color: #333;
}

.footer-links {
  text-align: center;
  margin-top: 20px;
  color: #666;
  font-size: 14px;
}

.footer-links a {
  color: #1677ff;
  cursor: pointer;
}

.footer-links a:hover {
  text-decoration: underline;
}
</style>
