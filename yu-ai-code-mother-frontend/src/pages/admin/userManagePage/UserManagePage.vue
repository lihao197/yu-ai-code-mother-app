<template>
  <div class="user-manage-page">
    <!-- 1. 搜索区域 -->
    <a-card :bordered="false" class="search-card">
      <a-form layout="inline" :model="searchParams" @finish="doSearch">
        <a-form-item label="账号">
          <a-input v-model:value="searchParams.userAccount" placeholder="请输入账号" allow-clear />
        </a-form-item>
        <a-form-item label="用户名">
          <a-input v-model:value="searchParams.userName" placeholder="请输入用户名" allow-clear />
        </a-form-item>
        <a-form-item>
          <a-button type="primary" html-type="submit">查询</a-button>
          <a-button style="margin-left: 8px" @click="resetSearch">重置</a-button>
        </a-form-item>
      </a-form>
    </a-card>

    <!-- 2. 表格区域 -->
    <a-card :bordered="false" style="margin-top: 16px">
      <div style="margin-bottom: 16px">
        <a-button type="primary" @click="openCreateModal">添加用户</a-button>
      </div>

      <a-table
        :columns="columns"
        :data-source="dataList"
        :pagination="pagination"
        :loading="loading"
        @change="handleTableChange"
        row-key="id"
      >
        <!-- 自定义渲染列 -->
        <template #bodyCell="{ column, record }">
          <template v-if="column.dataIndex === 'userAvatar'">
            <a-avatar :src="record.userAvatar" />
          </template>

          <template v-else-if="column.dataIndex === 'userRole'">
            <a-tag :color="record.userRole === 'admin' ? 'gold' : 'blue'">
              {{ record.userRole === 'admin' ? '管理员' : '普通用户' }}
            </a-tag>
          </template>

          <template v-else-if="column.dataIndex === 'createTime'">
            {{ formatTime(record.createTime) }}
          </template>

          <template v-else-if="column.dataIndex === 'action'">
            <a-space size="middle">
              <a-button type="link" @click="openEditModal(record)">编辑</a-button>
              <a-button type="link" danger @click="handleDelete(record)">删除</a-button>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 3. 添加/修改弹窗 -->
    <a-modal
      v-model:open="modalVisible"
      :title="isEdit ? '编辑用户' : '添加用户'"
      @ok="handleModalOk"
      :confirm-loading="submitLoading"
    >
      <a-form
        ref="formRef"
        :model="formState"
        :rules="rules"
        :label-col="{ span: 5 }"
        :wrapper-col="{ span: 18 }"
      >
        <a-form-item label="账号" name="userAccount">
          <a-input
            v-model:value="formState.userAccount"
            :disabled="isEdit"
            placeholder="请输入账号"
          />
        </a-form-item>
        <a-form-item v-if="!isEdit" label="密码" name="userPassword">
          <a-input-password v-model:value="formState.userPassword" placeholder="请输入密码" />
        </a-form-item>
        <a-form-item label="用户名" name="userName">
          <a-input v-model:value="formState.userName" placeholder="请输入用户名" />
        </a-form-item>
        <a-form-item label="头像地址" name="userAvatar">
          <a-input v-model:value="formState.userAvatar" placeholder="请输入头像 URL" />
        </a-form-item>
        <a-form-item label="角色" name="userRole">
          <a-select v-model:value="formState.userRole">
            <a-select-option value="user">普通用户</a-select-option>
            <a-select-option value="admin">管理员</a-select-option>
          </a-select>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { message, Modal } from 'ant-design-vue'
import type { FormInstance, TablePaginationConfig } from 'ant-design-vue'
import dayjs from 'dayjs'
import { listUserVoByPage, addUser, updateUser, deleteUser } from '@/api/userController'

// ================= 1. 表格定义 & 数据获取 =================

const loading = ref(false)
const dataList = ref<API.UserVO[]>([])
const total = ref(0)

const columns = [
  { title: 'ID', dataIndex: 'id', width: 80, ellipsis: true },
  { title: '账号', dataIndex: 'userAccount' },
  { title: '用户名', dataIndex: 'userName' },
  { title: '头像', dataIndex: 'userAvatar', width: 80 },
  { title: '角色', dataIndex: 'userRole' },
  { title: '创建时间', dataIndex: 'createTime' },
  { title: '操作', dataIndex: 'action', width: 150 },
]

const searchParams = reactive<API.UserQueryRequest>({
  // 默认值
  pageNum: 1,
  pageSize: 10,
})

const pagination = computed(() => ({
  current: searchParams.pageNum ?? 1,
  pageSize: searchParams.pageSize ?? 10,
  total: total.value,
  showSizeChanger: true,
  showTotal: (count: number) => `共 ${count} 条`,
}))

// 获取数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await listUserVoByPage({
      ...searchParams,
    })
    if (res.data.code === 0 && res.data.data) {
      dataList.value = res.data.data.records || []
      total.value = Number(res.data.data.totalRow) || 0
    } else {
      message.error(res.data.message || '获取数据失败')
    }
  } catch {
    message.error('网络异常')
  } finally {
    loading.value = false
  }
}

// 查询
const doSearch = () => {
  searchParams.pageNum = 1
  fetchData()
}

// 重置
const resetSearch = () => {
  searchParams.userAccount = ''
  searchParams.userName = ''
  doSearch()
}

// 翻页
const handleTableChange = (page: TablePaginationConfig) => {
  // pagination 只是 searchParams 的“镜像”
  // 不要去改 pagination！去改 searchParams！
  searchParams.pageNum = page.current ?? 1
  searchParams.pageSize = page.pageSize ?? 10
  fetchData()
}

// 格式化时间
const formatTime = (time?: string) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-'
}

// ================= 2. 弹窗表单操作 =================

const modalVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref<FormInstance>()

interface UserFormState {
  id?: string
  userAccount: string
  userPassword: string
  userName: string
  userAvatar: string
  userRole: string
}

const defaultFormState: UserFormState = {
  id: undefined,
  userAccount: '',
  userPassword: '',
  userName: '',
  userAvatar: '',
  userRole: 'user',
}
const formState = reactive<UserFormState>({ ...defaultFormState })

const rules = {
  userAccount: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  userPassword: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  userRole: [{ required: true, message: '请选择角色', trigger: 'change' }],
}

// 打开新增
const openCreateModal = () => {
  isEdit.value = false
  Object.assign(formState, defaultFormState)
  modalVisible.value = true
}

// 打开编辑
const openEditModal = (record: API.UserVO) => {
  isEdit.value = true
  Object.assign(formState, record)
  modalVisible.value = true
}

// 提交表单
const handleModalOk = async () => {
  try {
    await formRef.value?.validate()
    submitLoading.value = true

    let res
    if (isEdit.value) {
      res = await updateUser({ ...formState })
    } else {
      res = await addUser({ ...formState })
    }

    if (res.data.code === 0) {
      message.success(isEdit.value ? '修改成功' : '添加成功')
      modalVisible.value = false
      fetchData()
    } else {
      message.error(res.data.message || '操作失败')
    }
  } catch (error) {
    if (error && typeof error === 'object' && 'errorFields' in error) return
    message.error('请求异常')
  } finally {
    submitLoading.value = false
  }
}

// 删除用户
const handleDelete = (record: API.UserVO) => {
  Modal.confirm({
    title: '确认删除',
    content: `确定要删除用户 "${record.userName || record.userAccount}" 吗？此操作不可恢复。`,
    okText: '确定',
    cancelText: '取消',
    okType: 'danger',
    async onOk() {
      try {
        const res = await deleteUser({ id: record.id })
        if (res.data.code === 0) {
          message.success('删除成功')
          fetchData()
        } else {
          message.error(res.data.message || '删除失败')
        }
      } catch {
        message.error('请求异常')
      }
    },
  })
}

// 初始化
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.user-manage-page {
  padding: 24px;
  width: 100%;
  background-color: #f0f2f5;
  min-height: calc(100vh - 64px);
}
.search-card {
  margin-bottom: 16px;
}

</style>
