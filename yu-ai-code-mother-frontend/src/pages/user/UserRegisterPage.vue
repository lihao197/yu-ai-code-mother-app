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
        <!-- 1. 必填项部分 -->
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

        <!-- 分割线 -->
        <a-divider>选填信息</a-divider>

        <!-- 2. 非必填项部分 -->
        <a-form-item label="性别" name="gender">
          <a-radio-group v-model:value="formState.gender">
            <a-radio :value="0">女</a-radio>
            <a-radio :value="1">男</a-radio>
            <a-radio :value="2">保密</a-radio>
          </a-radio-group>
        </a-form-item>

        <a-form-item label="生日" name="birthday">
          <a-date-picker
            v-model:value="formState.birthday"
            style="width: 100%"
            placeholder="请选择生日"
            size="large"
          />
        </a-form-item>

        <a-form-item label="简介" name="userProfile">
          <a-textarea
            v-model:value="formState.userProfile"
            placeholder="介绍一下自己吧..."
            :rows="3"
            show-count
            :maxlength="200"
          />
        </a-form-item>

        <a-form-item label="来源" name="source">
          <a-select
            v-model:value="formState.source"
            placeholder="您是从哪里了解到我们的？"
            size="large"
          >
            <a-select-option value="github">GitHub</a-select-option>
            <a-select-option value="bilibili">B站</a-select-option>
            <a-select-option value="friend">朋友推荐</a-select-option>
            <a-select-option value="other">其他</a-select-option>
          </a-select>
        </a-form-item>

        <!-- 提交按钮 -->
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
import { register } from '@/api/userController.ts' // 🔥 替换为你生成的注册接口路径

const router = useRouter()
const loading = ref(false)

// 定义表单数据
const formState = reactive({
  userAccount: '',
  userPassword: '',
  checkPassword: '',
  userName: '',
  gender: undefined as number | undefined, // 0-女 1-男 2-保密
  birthday: undefined as any, // dayjs 对象
  userProfile: '',
  source: undefined as string | undefined,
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

// 提交表单逻辑
const onFinish = async (values: any) => {
  loading.value = true
  try {
    // 处理数据：日期需要转为字符串，性别如果没有填则不传
    const requestBody = {
      userAccount: values.userAccount,
      userPassword: values.userPassword,
      checkPassword: values.checkPassword,
      userName: values.userName,
      gender: values.gender,
      // dayjs 对象转 YYYY-MM-DD 格式字符串，如果没有选日期则为 undefined
      birthday: values.birthday ? values.birthday.format('YYYY-MM-DD') : undefined,
      userProfile: values.userProfile,
      source: values.source,
    }

    // 调用后端注册接口
    const res = await register(requestBody)

    // 假设后端 code === 0 代表注册成功
    if (res.data.code === 0) {
      message.success('注册成功！即将前往登录页面...')

      // 注册成功跳转到登录页
      setTimeout(() => {
        router.push('/user/login')
      }, 1500)
    } else {
      // 后端返回业务错误（如账号已存在）
      message.error(res.data.message || '注册失败，请稍后再试1111')
    }
  } catch (error: any) {
    // 如果是后端的错误，通常已经在全局拦截器处理过了，这里做兜底
    message.error(error.message || '网络异常，注册失败')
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
