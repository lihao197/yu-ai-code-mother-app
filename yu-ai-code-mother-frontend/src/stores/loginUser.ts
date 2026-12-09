import { ref, computed } from 'vue'
import { defineStore } from 'pinia'
import { getCurrentUser } from "@/api/userController.ts"

// 存储登录用户信息的文件
/**
 * 存放全局变量，以及如何更新这个全局变量。
 */
export const useLoginUserStore = defineStore('loginUser', () => {
  // 要存储的状态的默认值
  const loginUser = ref<API.LoginUserVO>({
    userName: '未知某帅哥',
  })

  // 获取登录用户信息
  async function fetchLoginUser() {
    const res = await getCurrentUser()
    if (res.data.code === 0 && res.data.data){
      // 从后端拿过来的数据赋值给前端的loginUer
      loginUser.value = res.data.data
    }
  }

  // 设置自定义的loginUser 更新登录用户信息
  async function setLoginUser(newLoginUser:any) {
    loginUser.value = newLoginUser
  }

  // 最后，需要把写的方法和状态变量全部导出
  return { loginUser, fetchLoginUser, setLoginUser }
})
