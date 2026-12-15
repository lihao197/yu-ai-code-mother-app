<template>
  <main class="edit-page">
    <a-card :bordered="false" class="edit-card">
      <div class="edit-heading">
        <div>
          <a-button type="link" class="back-link" @click="goBack">← 返回</a-button>
          <h1>{{ adminMode ? '编辑应用信息' : '修改应用名称' }}</h1>
          <p>
            {{
              adminMode
                ? '管理员可以修改应用名称、封面和优先级。'
                : '普通用户只能修改自己创建的应用名称。'
            }}
          </p>
        </div>
        <a-tag :color="adminMode ? 'gold' : 'blue'">
          {{ adminMode ? '管理员编辑' : '应用所有者编辑' }}
        </a-tag>
      </div>

      <a-result
        v-if="loading"
        title="正在加载应用信息"
        sub-title="请稍候…"
      >
        <template #icon><a-spin size="large" /></template>
      </a-result>

      <a-result
        v-else-if="errorMessage"
        status="warning"
        :title="accessDenied ? '无权限修改该应用' : '应用加载失败'"
        :sub-title="errorMessage"
      >
        <template #extra>
          <a-button type="primary" @click="goBack">返回</a-button>
        </template>
      </a-result>

      <div v-else class="edit-layout">
        <div class="form-area">
          <a-form
            ref="formRef"
            layout="vertical"
            :model="formState"
            :rules="rules"
            @finish="handleSubmit"
          >
            <AppEditorFields
              v-model:app-name="formState.appName"
              v-model:cover="formState.cover"
              v-model:priority="formState.priority"
              v-model:tags="formState.tags"
              :admin-mode="adminMode"
            />

            <div class="form-actions">
              <a-button type="primary" html-type="submit" :loading="submitting">保存修改</a-button>
              <a-button @click="goBack">取消</a-button>
            </div>
          </a-form>
        </div>

        <aside class="summary-area">
          <div class="cover-preview">
            <img v-if="formState.cover" :src="formState.cover" alt="应用封面预览" />
            <div v-else class="cover-preview-placeholder">
              {{ formState.appName?.slice(0, 1) || 'A' }}
            </div>
          </div>
          <h2>{{ formState.appName || '未命名应用' }}</h2>
          <p>{{ originalApp?.initPrompt || '暂无初始需求' }}</p>
          <div class="original-tags">
            <span>原标签</span>
            <div v-if="originalTags.length" class="original-tag-list">
              <a-tag v-for="tag in originalTags" :key="tag" color="blue">{{ tag }}</a-tag>
            </div>
            <span v-else class="empty-tags">未设置标签</span>
          </div>
          <a-descriptions :column="1" size="small" bordered>
            <a-descriptions-item label="应用 ID">{{ originalApp?.id }}</a-descriptions-item>
            <a-descriptions-item label="创建者">
              {{ originalApp?.user?.userName || originalApp?.user?.userAccount || '-' }}
            </a-descriptions-item>
            <a-descriptions-item label="创建时间">
              {{ formatTime(originalApp?.createTime) }}
            </a-descriptions-item>
          </a-descriptions>
        </aside>
      </div>
    </a-card>
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import type { FormInstance } from 'ant-design-vue'
import dayjs from 'dayjs'
import {
  getAppVoById,
  getAppVoByIdByAdmin,
  updateApp,
  updateAppByAdmin,
} from '@/api/appController'
import AppEditorFields from '@/components/AppEditorFields.vue'
import { normalizeAppTags } from '@/constants/appTags'
import { useLoginUserStore } from '@/stores/loginUser'

const route = useRoute()
const router = useRouter()
const loginUserStore = useLoginUserStore()
const loading = ref(true)
const submitting = ref(false)
const errorMessage = ref('')
const accessDenied = ref(false)
const originalApp = ref<API.AppVO>()
const formRef = ref<FormInstance>()

const adminMode = computed(() => route.meta.requiresAdmin === true)

const formState = reactive({
  appName: '',
  cover: '',
  priority: 0 as number | undefined,
  tags: [] as string[],
})

const originalTags = computed(() => normalizeAppTags(originalApp.value?.tags))

const rules = {
  appName: [
    { required: true, message: '请输入应用名称', trigger: 'blur' },
    { max: 50, message: '应用名称不能超过 50 个字符', trigger: 'blur' },
  ],
}

const formatTime = (time?: string) => (time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-')

const goBack = () => {
  if (adminMode.value) {
    router.push('/admin/appmanage')
    return
  }
  router.push('/')
}

const loadApp = async () => {
  const routeId = route.params.id
  const id = Array.isArray(routeId) ? routeId[0] : routeId
  if (!/^[1-9]\d*$/.test(id)) {
    errorMessage.value = '应用 ID 无效'
    loading.value = false
    return
  }

  loading.value = true
  errorMessage.value = ''
  accessDenied.value = false
  try {
    const res = adminMode.value
      ? await getAppVoByIdByAdmin({ id })
      : await getAppVoById({ id })
    if (res.data.code !== 0 || !res.data.data) {
      errorMessage.value = res.data.message || '应用不存在或已经被删除'
      return
    }

    const app = res.data.data
    if (
      !adminMode.value &&
      app.userId !== undefined &&
      app.userId !== loginUserStore.loginUser.id
    ) {
      accessDenied.value = true
      errorMessage.value = '普通用户只能修改自己创建的应用'
      return
    }

    originalApp.value = app
    formState.appName = app.appName || ''
    formState.cover = app.cover || ''
    formState.priority = app.priority ?? 0
    formState.tags = [...normalizeAppTags(app.tags)]
  } catch {
    errorMessage.value = '请检查网络或后端服务是否已经启动'
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (!originalApp.value?.id) {
    return
  }
  submitting.value = true
  try {
    const res = adminMode.value
      ? await updateAppByAdmin({
          id: originalApp.value.id,
          appName: formState.appName.trim(),
          cover: formState.cover.trim(),
          priority: formState.priority,
          tags: [...formState.tags],
        })
      : await updateApp({
          id: originalApp.value.id,
          appName: formState.appName.trim(),
          tags: [...formState.tags],
        })

    if (res.data.code !== 0) {
      message.error(res.data.message || '保存失败')
      return
    }
    message.success('应用信息已更新')
    goBack()
  } catch {
    message.error('保存失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

onMounted(loadApp)
</script>

<style scoped>
.edit-page {
  padding-bottom: 32px;
}

.edit-card {
  border: 1px solid #e8ebf2;
  border-radius: 18px;
  box-shadow: 0 12px 32px rgba(34, 48, 76, 0.06);
}

.edit-heading {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #edf0f5;
}

.back-link {
  padding-left: 0;
  color: #667085;
}

.edit-heading h1 {
  margin: 8px 0 6px;
  color: #172033;
  font-size: 24px;
}

.edit-heading p {
  margin: 0;
  color: #667085;
}

.edit-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 340px;
  gap: 48px;
  padding: 28px 12px 4px;
}

.form-area {
  max-width: 660px;
}

.form-actions {
  display: flex;
  gap: 10px;
  margin-top: 26px;
}

.summary-area {
  padding: 20px;
  border: 1px solid #e8ebf2;
  border-radius: 16px;
  background: #f8faff;
}

.cover-preview {
  height: 150px;
  overflow: hidden;
  border-radius: 12px;
  background: #e9eff9;
}

.cover-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-preview-placeholder {
  display: grid;
  width: 100%;
  height: 100%;
  place-items: center;
  color: #fff;
  font-size: 38px;
  font-weight: 700;
  background:
    radial-gradient(circle at 20% 20%, rgba(255, 255, 255, 0.8), transparent 32%),
    linear-gradient(135deg, #4b8df8, #7b61e8);
}

.summary-area h2 {
  margin: 16px 0 6px;
  color: #1d2939;
  font-size: 18px;
}

.summary-area > p {
  display: -webkit-box;
  margin: 0 0 18px;
  overflow: hidden;
  color: #667085;
  font-size: 13px;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 3;
}

.original-tags {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 0 16px;
  margin-bottom: 16px;
  border-top: 1px solid #e8edf5;
  border-bottom: 1px solid #e8edf5;
}

.original-tags > span:first-child {
  flex: none;
  color: #667085;
  font-size: 13px;
}

.original-tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.original-tag-list :deep(.ant-tag) {
  margin: 0;
}

.empty-tags {
  color: #98a2b3;
  font-size: 13px;
}

@media (max-width: 900px) {
  .edit-layout {
    grid-template-columns: 1fr;
  }

  .summary-area {
    max-width: 520px;
  }
}

@media (max-width: 560px) {
  .edit-heading {
    flex-direction: column;
  }
}
</style>
