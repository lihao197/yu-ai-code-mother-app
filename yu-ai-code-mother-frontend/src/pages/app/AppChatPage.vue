<template>
  <main class="chat-page">
    <header class="chat-topbar">
      <div class="app-heading">
        <a-button type="text" class="back-button" @click="goBack">← 返回</a-button>
        <div class="app-title-block">
          <div class="title-line">
            <h1>{{ getAppDisplayName(appInfo) }}</h1>
            <a-tag v-if="appInfo?.priority === GOOD_APP_PRIORITY" color="gold">精选</a-tag>
            <a-tag v-if="isOwner" color="blue">我的应用</a-tag>
          </div>
          <p>
            {{ loading ? '正在加载应用信息…' : `${appInfo?.user?.userName || '创作者'} 创建于 ${formatTime(appInfo?.createTime)}` }}
          </p>
        </div>
      </div>

      <div class="topbar-actions">
        <a
          v-if="deployedUrl"
          :href="deployedUrl"
          target="_blank"
          rel="noopener noreferrer"
          class="deployed-link"
        >
          已部署版本
        </a>
        <AppDetailPopover
          :app="appInfo"
          :can-manage="canManageApp"
          :disabled="loading"
          @edit="openAppEditor"
          @delete="handleDeleteApp"
        />
        <a-button
          type="primary"
          :loading="deploying"
          :disabled="!isOwner || loading"
          @click="handleDeploy"
        >
          部署应用
        </a-button>
      </div>
    </header>

    <a-result
      v-if="loadError"
      class="full-result"
      status="warning"
      title="应用暂时无法打开"
      :sub-title="loadError"
    >
      <template #extra>
        <a-button type="primary" @click="loadApp">重新加载</a-button>
        <a-button @click="goHome">返回首页</a-button>
      </template>
    </a-result>

    <section v-else class="workspace">
      <div class="conversation-panel">
        <div ref="messageListRef" class="message-list">
          <div v-if="loading" class="center-state">
            <a-spin size="large" />
            <span>正在准备生成环境…</span>
          </div>

          <div v-else-if="!messages.length" class="conversation-empty">
            <div class="assistant-orb">AI</div>
            <h2>{{ isOwner ? '继续描述你想实现的内容' : '查看应用信息' }}</h2>
            <p v-if="isOwner">
              输入修改要求，AI 会基于当前应用继续调整页面。生成结束后可在右侧查看效果。
            </p>
            <p v-else>当前为只读详情页，你可以查看应用介绍和右侧生成效果。</p>
            <div class="initial-prompt">
              <span>初始需求</span>
              <p>{{ appInfo?.initPrompt || '暂无初始需求' }}</p>
            </div>
          </div>

          <div
            v-for="item in messages"
            :key="item.id"
            class="message-row"
            :class="`message-row--${item.role}`"
          >
            <a-avatar v-if="item.role === 'assistant'" class="message-avatar assistant-avatar">
              AI
            </a-avatar>
            <div class="message-main">
              <div class="message-meta">
                <span>{{ item.role === 'assistant' ? 'AI 助手' : '你' }}</span>
                <span v-if="item.status === 'streaming'" class="stream-status">
                  <i></i>
                  正在生成
                </span>
              </div>
              <div class="message-bubble" :class="{ 'message-bubble--error': item.status === 'error' }">
                <MarkdownRenderer
                  v-if="item.role === 'assistant'"
                  :content="item.content || '正在思考…'"
                />
                <span v-else>{{ item.content }}</span>
              </div>
            </div>
            <a-avatar v-if="item.role === 'user'" class="message-avatar user-avatar">
              {{ loginUserStore.loginUser.userName?.slice(0, 1) || '你' }}
            </a-avatar>
          </div>
        </div>

        <div class="composer">
          <template v-if="isOwner">
            <a-textarea
              v-model:value="inputMessage"
              class="composer-input"
              :auto-size="{ minRows: 2, maxRows: 5 }"
              :maxlength="2000"
              :disabled="generating"
              placeholder="请描述你想生成的网站，越详细效果越好哦"
              @keydown.ctrl.enter.prevent="sendCurrentMessage"
              @keydown.meta.enter.prevent="sendCurrentMessage"
            />
            <div class="composer-footer">
              <span>{{ generating ? 'AI 正在输出，请稍候' : 'Enter 换行，Ctrl / ⌘ + Enter 发送' }}</span>
              <a-space>
                <a-button v-if="generating" danger @click="stopGenerating">停止生成</a-button>
                <a-button
                  v-else
                  type="primary"
                  :disabled="!inputMessage.trim()"
                  @click="sendCurrentMessage"
                >
                  发送
                </a-button>
              </a-space>
            </div>
          </template>
          <a-alert
            v-else
            type="info"
            show-icon
            message="只有应用创建者可以在对话中继续生成，你当前处于只读查看模式。"
          />
        </div>
      </div>

      <div class="preview-panel">
        <div class="preview-toolbar">
          <div class="preview-title">
            <span class="preview-dot"></span>
            <strong>{{ previewMode === 'code' ? '代码查看' : '页面预览' }}</strong>
            <span v-if="currentVersion > 0" class="version-badge">
              V{{ previewMode === 'code' ? activeVersion || currentVersion : currentVersion }}
            </span>
          </div>

          <div class="preview-actions">
            <a-dropdown
              :trigger="['click']"
              :disabled="versionCount === 0 || generating || rollingBack"
            >
              <a-button size="small" :loading="rollingBack">
                版本 {{ currentVersion > 0 ? `V${currentVersion}` : '' }} ▾
              </a-button>
              <template #overlay>
                <a-menu class="version-menu" @click="handleVersionMenuClick">
                  <a-menu-item
                    v-for="version in versionList"
                    :key="String(version)"
                    :disabled="version === currentVersion || !canManageApp || rollingBack"
                  >
                    <div class="version-menu-item">
                      <span>V{{ version }}</span>
                      <span class="version-tags">
                        <a-tag v-if="version === latestVersion" color="blue">最新</a-tag>
                        <a-tag v-if="version === currentVersion" color="green">当前</a-tag>
                      </span>
                    </div>
                  </a-menu-item>
                </a-menu>
              </template>
            </a-dropdown>

            <a-button
              size="small"
              :disabled="versionCount < 2"
              :title="versionCount < 2 ? '至少生成两个版本后才能对比' : ''"
              @click="compareModalOpen = true"
            >
              版本对比
            </a-button>
            <a-button
              size="small"
              :disabled="versionCount === 0 || generating"
              @click="toggleViewMode"
            >
              {{ previewMode === 'code' ? '查看页面' : '查看代码' }}
            </a-button>
            <template v-if="previewMode === 'page' && previewVisible">
              <a-button size="small" @click="refreshPreview">刷新</a-button>
              <a-button size="small" type="link" :href="previewUrl" target="_blank">
                新窗口打开
              </a-button>
            </template>
          </div>
        </div>

        <div
          v-if="previewMode === 'code' && versionCount > 0 && !generating"
          class="preview-code-wrap"
        >
          <VersionCodeView
            :content="versionCode"
            :title="`V${activeVersion || currentVersion} 版本代码`"
            :loading="codeLoading"
          />
        </div>

        <div v-else-if="!previewVisible" class="preview-placeholder">
          <div class="preview-placeholder-icon">
            <span></span>
            <span></span>
            <span></span>
          </div>
          <h3>{{ generating ? 'AI 正在编写页面' : '生成完成后在这里查看效果' }}</h3>
          <p>
            {{
              generating
                ? '代码会通过流式接口实时返回，全部完成后自动刷新预览。'
                : '在左侧输入你的需求，生成结束即可看到完整网站。'
            }}
          </p>
          <div v-if="generating" class="preview-progress">
            <span></span>
          </div>
        </div>

        <div v-else class="preview-frame-wrap">
          <div v-if="!previewLoaded" class="preview-loading">
            <a-spin />
            <span>正在加载页面…</span>
          </div>
          <iframe
            :key="previewKey"
            :src="previewUrl"
            class="preview-frame"
            title="应用页面预览"
            sandbox="allow-forms allow-modals allow-popups allow-same-origin allow-scripts"
            @load="previewLoaded = true"
          ></iframe>
        </div>
      </div>
    </section>

    <AppEditModal
      v-model:open="appEditorOpen"
      :app="appInfo"
      :admin-mode="isAdmin"
      @saved="handleAppSaved"
    />
    <VersionCompareModal
      v-model:open="compareModalOpen"
      :app-id="appInfo?.id"
      :latest-version="latestVersion"
      :current-version="currentVersion"
    />
  </main>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import dayjs from 'dayjs'
import { message, Modal } from 'ant-design-vue'
import {
  compareAppVersions,
  deleteApp,
  deleteAppByAdmin,
  deployApp,
  getAppVoById,
  rollbackAppVersion,
} from '@/api/appController'
import { streamChatGen } from '@/api/appStream'
import AppDetailPopover from '@/components/AppDetailPopover.vue'
import AppEditModal from '@/components/AppEditModal.vue'
import MarkdownRenderer from '@/components/MarkdownRenderer.vue'
import VersionCodeView from '@/components/VersionCodeView.vue'
import VersionCompareModal from '@/components/VersionCompareModal.vue'
import { useLoginUserStore } from '@/stores/loginUser'
import {
  GOOD_APP_PRIORITY,
  getAppDisplayName,
  getAppPreviewUrl,
  resolveDeployUrl,
} from '@/utils/app'

interface ChatMessage {
  id: number
  role: 'user' | 'assistant'
  content: string
  status: 'complete' | 'streaming' | 'error'
}

const route = useRoute()
const router = useRouter()
const loginUserStore = useLoginUserStore()
const appInfo = ref<API.AppVO>()
const loading = ref(true)
const loadError = ref('')
const messages = ref<ChatMessage[]>([])
const inputMessage = ref('')
const generating = ref(false)
const previewVisible = ref(false)
const previewLoaded = ref(false)
const previewKey = ref(0)
const previewMode = ref<'page' | 'code'>('page')
const deploying = ref(false)
const deployedUrl = ref('')
const messageListRef = ref<HTMLElement>()
const appEditorOpen = ref(false)
const compareModalOpen = ref(false)
const rollingBack = ref(false)
const codeLoading = ref(false)
const versionCode = ref('')
const activeVersion = ref(0)

let streamController: AbortController | null = null
let messageSequence = 0
let hasAutoStarted = false

const appId = computed(() => {
  const id = route.params.id
  return Array.isArray(id) ? id[0] : id
})
const isOwner = computed(
  () => Boolean(appInfo.value?.userId && appInfo.value.userId === loginUserStore.loginUser.id),
)
const isAdmin = computed(() => loginUserStore.loginUser.userRole === 'admin')
const canManageApp = computed(
  () => Boolean(appInfo.value?.id && (isOwner.value || isAdmin.value)),
)
const previewUrl = computed(() => getAppPreviewUrl(appInfo.value))
const latestVersion = computed(() => {
  const latest = Number(appInfo.value?.latestVersion ?? 0)
  const current = Number(appInfo.value?.currentVersion ?? 0)
  return Math.max(Number.isFinite(latest) ? latest : 0, Number.isFinite(current) ? current : 0)
})
const currentVersion = computed(() => {
  const current = Number(appInfo.value?.currentVersion ?? 0)
  return Number.isFinite(current) ? current : 0
})
const versionCount = computed(() => latestVersion.value)
const versionList = computed(() =>
  Array.from({ length: latestVersion.value }, (_, index) => latestVersion.value - index),
)

const formatTime = (time?: string) => (time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '未知时间')

const goBack = () => {
  if (window.history.length > 1) {
    router.back()
  } else {
    router.push('/')
  }
}

const goHome = () => router.push('/')

const scrollToBottom = async () => {
  await nextTick()
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}

const refreshPreview = () => {
  if (previewMode.value === 'code') {
    loadVersionCode(currentVersion.value)
    return
  }
  previewLoaded.value = false
  previewKey.value += 1
}

const refreshAppMetadata = async (): Promise<void> => {
  if (!appId.value) {
    return
  }
  try {
    const response = await getAppVoById({ id: appId.value })
    if (response.data.code === 0 && response.data.data && appInfo.value) {
      appInfo.value = {
        ...appInfo.value,
        ...response.data.data,
      }
      if (currentVersion.value > 0 && activeVersion.value === 0) {
        activeVersion.value = currentVersion.value
      }
    }
  } catch {
    // 版本信息刷新失败不影响已经展示的预览
  }
}

const loadVersionCode = async (version: number): Promise<void> => {
  if (!appId.value || !version || codeLoading.value) {
    return
  }
  if (activeVersion.value !== version) {
    versionCode.value = ''
  }
  codeLoading.value = true
  try {
    const response = await compareAppVersions({
      appId: appId.value,
      version1: version,
      version2: version,
    })
    if (response.data.code !== 0 || !response.data.data) {
      message.error(response.data.message || '读取版本代码失败')
      return
    }
    activeVersion.value = version
    versionCode.value = response.data.data.content1 || ''
  } catch {
    message.error('读取版本代码失败，请稍后重试')
  } finally {
    codeLoading.value = false
  }
}

const toggleViewMode = () => {
  if (previewMode.value === 'code') {
    previewMode.value = 'page'
    previewVisible.value = true
    previewLoaded.value = false
    previewKey.value += 1
    return
  }

  previewMode.value = 'code'
  activeVersion.value = currentVersion.value
  loadVersionCode(currentVersion.value)
}

const rollbackToVersion = async (version: number): Promise<void> => {
  if (!appId.value || rollingBack.value) {
    return
  }
  rollingBack.value = true
  try {
    const response = await rollbackAppVersion({
      appId: appId.value,
      currentVersion: currentVersion.value,
      rollbackVersion: version,
    })
    if (response.data.code !== 0 || !response.data.data) {
      message.error(response.data.message || '版本回退失败')
      return
    }

    const rolledVersion = response.data.data.currentVersion ?? version
    if (appInfo.value) {
      appInfo.value = {
        ...appInfo.value,
        currentVersion: rolledVersion,
        latestVersion: latestVersion.value,
      }
    }
    activeVersion.value = rolledVersion
    versionCode.value = response.data.data.rollbackVersionContent || ''

    if (previewMode.value === 'page') {
      previewVisible.value = true
      previewLoaded.value = false
      previewKey.value += 1
    }
    message.success(`已回退到 V${rolledVersion}`)
  } catch {
    message.error('版本回退失败，请稍后重试')
  } finally {
    rollingBack.value = false
  }
}

const handleVersionMenuClick = ({ key }: { key: string | number }) => {
  const version = Number(key)
  if (
    !Number.isInteger(version) ||
    version <= 0 ||
    version === currentVersion.value ||
    !canManageApp.value
  ) {
    return
  }

  Modal.confirm({
    title: '回退应用版本',
    content: `确定将当前版本 V${currentVersion.value} 回退到 V${version} 吗？回退后页面将展示该历史版本。`,
    okText: '确认回退',
    cancelText: '取消',
    async onOk() {
      await rollbackToVersion(version)
    },
  })
}

const sendMessage = async (rawMessage: string) => {
  const text = rawMessage.trim()
  if (!text || generating.value || !isOwner.value || !appId.value) {
    return
  }

  inputMessage.value = ''
  messages.value.push({
    id: ++messageSequence,
    role: 'user',
    content: text,
    status: 'complete',
  })

  const assistantMessage: ChatMessage = {
    id: ++messageSequence,
    role: 'assistant',
    content: '',
    status: 'streaming',
  }
  messages.value.push(assistantMessage)
  generating.value = true
  previewMode.value = 'page'
  previewVisible.value = false
  previewLoaded.value = false
  await scrollToBottom()

  streamController = new AbortController()
  try {
    await streamChatGen(
      { appId: appId.value, message: text },
      {
        onMessage(chunk) {
          assistantMessage.content += chunk
          scrollToBottom()
        },
        onDone() {
          assistantMessage.status = 'complete'
          assistantMessage.content ||= '页面已生成完成。'
          previewVisible.value = true
          previewLoaded.value = false
          previewKey.value += 1
          message.success('页面生成完成')
          scrollToBottom()
          void refreshAppMetadata().then(() => {
            if (currentVersion.value > 0) {
              activeVersion.value = currentVersion.value
            }
          })
        },
      },
      streamController.signal,
    )
  } catch (error) {
    if (streamController?.signal.aborted) {
      assistantMessage.status = 'complete'
      assistantMessage.content ||= '已停止生成。'
      return
    }
    const errorMessage = error instanceof Error ? error.message : '生成失败'
    assistantMessage.status = 'error'
    assistantMessage.content = errorMessage
    message.error(errorMessage)
  } finally {
    if (streamController?.signal.aborted) {
      assistantMessage.status = 'complete'
      assistantMessage.content ||= '已停止生成。'
    }
    generating.value = false
    streamController = null
    scrollToBottom()
  }
}

const sendCurrentMessage = () => {
  sendMessage(inputMessage.value)
}

const stopGenerating = () => {
  streamController?.abort()
}

const loadApp = async () => {
  loading.value = true
  loadError.value = ''
  try {
    const res = await getAppVoById({ id: appId.value })
    if (res.data.code !== 0 || !res.data.data) {
      loadError.value = res.data.message || '应用不存在或已经被删除'
      return
    }
    appInfo.value = res.data.data
    activeVersion.value = currentVersion.value
    if (!isOwner.value || route.query.preview === '1') {
      previewVisible.value = Boolean(previewUrl.value)
      previewKey.value += 1
    }
    if (isOwner.value && route.query.init === '1' && !hasAutoStarted) {
      hasAutoStarted = true
      const initPrompt = appInfo.value.initPrompt?.trim()
      await router.replace({ name: 'appChat', params: { id: appId.value } })
      if (initPrompt) {
        await nextTick()
        sendMessage(initPrompt)
      }
    }
  } catch {
    loadError.value = '请检查网络或后端服务是否已经启动'
  } finally {
    loading.value = false
  }
}

const handleDeploy = async () => {
  if (!isOwner.value || !appId.value) {
    message.warning('只有应用创建者可以部署')
    return
  }
  deploying.value = true
  try {
    const res = await deployApp({ appId: appId.value })
    if (res.data.code !== 0) {
      message.error(res.data.message || '部署失败')
      return
    }
    const url = resolveDeployUrl(res.data.data)
    if (!url) {
      message.error('部署成功，但没有获取到访问地址')
      return
    }
    deployedUrl.value = url
    message.success('部署成功，已在新窗口打开')
    window.open(url, '_blank', 'noopener,noreferrer')
  } catch {
    message.error('部署失败，请稍后重试')
  } finally {
    deploying.value = false
  }
}

const openAppEditor = () => {
  if (!appInfo.value) {
    return
  }
  appEditorOpen.value = true
}

const handleAppSaved = (updates: Partial<API.AppVO>) => {
  if (appInfo.value) {
    appInfo.value = {
      ...appInfo.value,
      ...updates,
    }
  }
}

const handleDeleteApp = () => {
  if (!appInfo.value?.id) {
    return
  }
  const id = appInfo.value.id
  Modal.confirm({
    title: '删除应用',
    content: `确定删除“${getAppDisplayName(appInfo.value)}”吗？删除后无法恢复。`,
    okText: '删除',
    okType: 'danger',
    cancelText: '取消',
    async onOk() {
      const response = isAdmin.value
        ? await deleteAppByAdmin({ id })
        : await deleteApp({ id })
      if (response.data.code !== 0) {
        message.error(response.data.message || '删除失败')
        return
      }
      message.success('应用已删除')
      await router.push('/')
    },
  })
}

onMounted(() => {
  if (!/^[1-9]\d*$/.test(appId.value)) {
    loading.value = false
    loadError.value = '应用 ID 无效'
    return
  }
  loadApp()
})

onBeforeUnmount(() => {
  streamController?.abort()
})
</script>

<style scoped>
.chat-page {
  display: flex;
  height: calc(100vh - 64px);
  min-height: 640px;
  flex-direction: column;
  background: #f5f7fb;
}

.chat-topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  min-height: 58px;
  padding: 8px 14px;
  border-bottom: 1px solid #e5e9f1;
  background: #fff;
}

.app-heading {
  display: flex;
  align-items: center;
  min-width: 0;
  gap: 10px;
}

.back-button {
  flex: none;
}

.app-title-block {
  min-width: 0;
}

.title-line {
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-line h1 {
  max-width: min(560px, 50vw);
  margin: 0;
  overflow: hidden;
  color: #172033;
  font-size: 18px;
  font-weight: 650;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.app-title-block p {
  margin: 2px 0 0;
  color: #98a2b3;
  font-size: 12px;
}

.topbar-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  flex: none;
  flex-wrap: wrap;
  gap: 12px;
}

.deployed-link {
  color: #1677ff;
  font-size: 13px;
}

.workspace {
  display: grid;
  flex: 1;
  min-height: 0;
  grid-template-columns: minmax(0, 2fr) minmax(0, 3fr);
}

.conversation-panel {
  display: flex;
  min-width: 0;
  min-height: 0;
  flex-direction: column;
  border-right: 1px solid #e5e9f1;
  background: #fff;
}

.message-list {
  flex: 1;
  min-height: 0;
  padding: 18px 16px;
  overflow-y: auto;
}

.center-state {
  display: flex;
  height: 100%;
  min-height: 300px;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 14px;
  color: #667085;
}

.conversation-empty {
  display: flex;
  height: 100%;
  min-height: 320px;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  padding: 12px;
  text-align: center;
}

.assistant-orb {
  display: grid;
  width: 60px;
  height: 60px;
  place-items: center;
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  border-radius: 20px;
  background: linear-gradient(145deg, #1677ff, #7047eb);
  box-shadow: 0 14px 30px rgba(87, 84, 220, 0.25);
}

.conversation-empty h2 {
  margin: 18px 0 8px;
  color: #1d2939;
  font-size: 20px;
}

.conversation-empty > p {
  max-width: 420px;
  margin: 0;
  color: #667085;
  line-height: 1.7;
}

.initial-prompt {
  width: min(100%, 430px);
  padding: 14px 16px;
  margin-top: 16px;
  text-align: left;
  border: 1px solid #e5e9f1;
  border-radius: 12px;
  background: #f8faff;
}

.initial-prompt span {
  color: #7a8699;
  font-size: 12px;
}

.initial-prompt p {
  margin: 4px 0 0;
  color: #344054;
  line-height: 1.65;
}

.message-row {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-bottom: 16px;
}

.message-row--user {
  justify-content: flex-end;
}

.message-main {
  max-width: calc(100% - 52px);
}

.message-row--user .message-main {
  display: flex;
  align-items: flex-end;
  flex-direction: column;
}

.message-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 0 5px 2px;
  color: #98a2b3;
  font-size: 12px;
}

.message-meta > span:first-child {
  color: #475467;
  font-weight: 600;
}

.stream-status {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: #1677ff;
}

.stream-status i {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #1677ff;
  animation: pulse 1s infinite;
}

.message-avatar {
  flex: none;
}

.assistant-avatar {
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  background: linear-gradient(145deg, #1677ff, #7047eb);
}

.user-avatar {
  color: #fff;
  background: #475467;
}

.message-bubble {
  max-width: 100%;
  padding: 12px 14px;
  color: #344054;
  line-height: 1.7;
  border: 1px solid #e5e9f1;
  border-radius: 4px 14px 14px;
  background: #f7f9fc;
}

.message-row--user .message-bubble {
  color: #fff;
  border: 0;
  border-radius: 14px 4px 14px 14px;
  background: #1677ff;
}

.message-bubble--error {
  color: #b42318;
  border-color: #fecdca;
  background: #fffbfa;
}

.message-bubble pre {
  max-height: 380px;
  margin: 0;
  overflow: auto;
  white-space: pre-wrap;
  overflow-wrap: anywhere;
  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', monospace;
  font-size: 12px;
  line-height: 1.65;
}

.composer {
  padding: 10px 12px 12px;
  border-top: 1px solid #e5e9f1;
  background: #fff;
}

.composer-input {
  padding: 10px 12px;
  border-radius: 12px;
  resize: none;
}

.composer-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 10px;
}

.composer-footer > span {
  color: #98a2b3;
  font-size: 12px;
}

.preview-panel {
  display: flex;
  min-width: 0;
  min-height: 0;
  flex-direction: column;
  background: #fff;
}

.preview-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  min-height: 38px;
  padding: 6px 10px;
  border-bottom: 1px solid #dfe4ec;
  background: #f8fafc;
}

.preview-title {
  display: flex;
  align-items: center;
  flex: none;
  gap: 8px;
  color: #344054;
  font-size: 13px;
}

.version-badge {
  padding: 1px 6px;
  color: #1677ff;
  font-size: 11px;
  border-radius: 5px;
  background: #eaf3ff;
}

.preview-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: 6px;
}

.version-menu-item {
  display: flex;
  min-width: 128px;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
}

.version-tags {
  display: inline-flex;
  gap: 4px;
}

.version-tags :deep(.ant-tag) {
  margin: 0;
  font-size: 10px;
  line-height: 17px;
}

.preview-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #12b76a;
  box-shadow: 0 0 0 3px rgba(18, 183, 106, 0.14);
}

.preview-placeholder {
  display: flex;
  flex: 1;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  padding: 32px;
  text-align: center;
}

.preview-placeholder-icon {
  display: flex;
  width: 96px;
  height: 72px;
  align-items: center;
  justify-content: center;
  gap: 7px;
  border: 1px solid #d7deea;
  border-radius: 16px;
  background: #fff;
  box-shadow: 0 12px 30px rgba(60, 78, 109, 0.08);
}

.preview-placeholder-icon span {
  width: 9px;
  height: 9px;
  border-radius: 50%;
  background: #cfd8e6;
}

.preview-placeholder-icon span:first-child {
  background: #ff8faf;
}

.preview-placeholder-icon span:nth-child(2) {
  background: #ffd166;
}

.preview-placeholder-icon span:nth-child(3) {
  background: #61d095;
}

.preview-placeholder h3 {
  margin: 20px 0 8px;
  color: #344054;
  font-size: 17px;
}

.preview-placeholder p {
  max-width: 420px;
  margin: 0;
  color: #7a8699;
}

.preview-progress {
  width: 180px;
  height: 3px;
  margin-top: 22px;
  overflow: hidden;
  border-radius: 999px;
  background: #dce2ec;
}

.preview-progress span {
  display: block;
  width: 45%;
  height: 100%;
  border-radius: inherit;
  background: #1677ff;
  animation: loading 1.2s ease-in-out infinite;
}

.preview-frame-wrap {
  position: relative;
  flex: 1;
  min-height: 0;
  margin: 0;
  overflow: hidden;
  border: 0;
  border-radius: 0;
  background: #fff;
}

.preview-code-wrap {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

.preview-frame {
  width: 100%;
  height: 100%;
  border: 0;
  background: #fff;
}

.preview-loading {
  position: absolute;
  z-index: 1;
  display: flex;
  inset: 0;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 12px;
  color: #667085;
  background: #fff;
}

.full-result {
  flex: 1;
}

@keyframes pulse {
  50% {
    opacity: 0.3;
    transform: scale(0.78);
  }
}

@keyframes loading {
  from {
    transform: translateX(-100%);
  }
  to {
    transform: translateX(320%);
  }
}

@media (max-width: 900px) {
  .chat-page {
    height: auto;
    min-height: calc(100vh - 64px);
  }

  .workspace {
    grid-template-columns: 1fr;
  }

  .conversation-panel {
    min-height: 650px;
    border-right: 0;
    border-bottom: 1px solid #e5e9f1;
  }

  .preview-panel {
    min-height: 620px;
  }
}

@media (max-width: 560px) {
  .chat-topbar {
    align-items: flex-start;
    flex-direction: column;
  }

  .topbar-actions {
    width: 100%;
    justify-content: flex-end;
  }

  .title-line h1 {
    max-width: 62vw;
  }

  .composer-footer {
    align-items: flex-start;
    flex-direction: column;
  }

  .preview-toolbar {
    align-items: flex-start;
    flex-direction: column;
  }

  .preview-actions {
    justify-content: flex-start;
  }
}
</style>
