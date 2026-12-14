<template>
  <main class="home-page">
    <section class="hero">
      <div class="hero-glow hero-glow--left"></div>
      <div class="hero-glow hero-glow--right"></div>
      <div class="hero-content">
        <a-tag class="hero-tag">AI 应用生成平台</a-tag>
        <h1>把想法说出来，让 AI 帮你做成网站</h1>
        <p class="hero-subtitle">描述你的应用创意，AI 会生成页面、完善交互，并实时展示最终效果。</p>

        <div class="prompt-box">
          <a-textarea
            v-model:value="prompt"
            class="prompt-input"
            :auto-size="{ minRows: 3, maxRows: 6 }"
            :maxlength="1000"
            show-count
            placeholder="例如：做一个简洁的旅行相册网站，包含首页、相册列表和照片详情，支持搜索和分类筛选。"
            @keydown.ctrl.enter.prevent="handleCreate"
            @keydown.meta.enter.prevent="handleCreate"
          />
          <div class="prompt-footer">
            <span>Ctrl / ⌘ + Enter 快速开始</span>
            <a-button
              type="primary"
              size="large"
              :loading="creating"
              :disabled="!prompt.trim()"
              @click="handleCreate"
            >
              开始生成
            </a-button>
          </div>
        </div>

        <div class="hero-points">
          <span>自然语言生成</span>
          <span>实时预览</span>
          <span>一键部署</span>
        </div>
      </div>
    </section>

    <section class="app-section">
      <div class="section-heading">
        <div>
          <div class="section-title-row">
            <h2>我的应用</h2>
            <a-tag v-if="loginUserStore.loginUser.id" color="blue">{{ myTotal }}</a-tag>
          </div>
          <p>继续完善你的创意，或管理已经生成的应用。</p>
        </div>
        <a-input-search
          v-model:value="myQuery.appName"
          class="section-search"
          allow-clear
          enter-button="搜索"
          placeholder="按应用名称搜索"
          @search="searchMyApps"
        />
      </div>

      <div v-if="!loginUserStore.loginUser.id" class="login-empty">
        <div class="empty-symbol">AI</div>
        <div>
          <h3>登录后查看你的应用</h3>
          <p>你的每一次生成都会保存在个人应用列表中。</p>
        </div>
        <a-button type="primary" @click="goToLogin">立即登录</a-button>
      </div>

      <template v-else>
        <a-spin :spinning="myLoading">
          <div v-if="myApps.length" class="app-grid">
            <AppCard
              v-for="app in myApps"
              :key="app.id"
              :app="app"
              owned
              @open="openApp"
              @edit="editApp"
              @delete="deleteMyApp"
            />
          </div>
          <a-empty v-else class="section-empty" description="还没有应用，输入一个想法开始创作吧" />
        </a-spin>

        <div v-if="myTotal > myQuery.pageSize" class="pagination-row">
          <a-pagination
            :current="myQuery.pageNum"
            :page-size="myQuery.pageSize"
            :total="myTotal"
            show-less-items
            @change="changeMyPage"
          />
        </div>
      </template>
    </section>

    <section class="app-section featured-section">
      <div class="section-heading">
        <div>
          <div class="section-title-row">
            <h2>精选应用</h2>
            <a-tag color="gold">灵感发现</a-tag>
          </div>
          <p>看看其他创作者用 AI 实现了哪些有意思的想法。</p>
        </div>
        <a-input-search
          v-model:value="goodQuery.appName"
          class="section-search"
          allow-clear
          enter-button="搜索"
          placeholder="按应用名称搜索"
          @search="searchGoodApps"
        />
      </div>

      <a-spin :spinning="goodLoading">
        <div v-if="goodApps.length" class="app-grid">
          <AppCard v-for="app in goodApps" :key="app.id" :app="app" @open="openApp" />
        </div>
        <a-empty v-else class="section-empty" description="暂时还没有精选应用" />
      </a-spin>

      <div v-if="goodTotal > goodQuery.pageSize" class="pagination-row">
        <a-pagination
          :current="goodQuery.pageNum"
          :page-size="goodQuery.pageSize"
          :total="goodTotal"
          show-less-items
          @change="changeGoodPage"
        />
      </div>
    </section>
  </main>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message, Modal } from 'ant-design-vue'
import AppCard from '@/components/AppCard.vue'
import {
  addApp,
  deleteApp,
  listGoodAppVoByPage,
  listMyAppVoByPage,
} from '@/api/appController'
import { useLoginUserStore } from '@/stores/loginUser'

const router = useRouter()
const loginUserStore = useLoginUserStore()
const prompt = ref('')
const creating = ref(false)

const myApps = ref<API.AppVO[]>([])
const myTotal = ref(0)
const myLoading = ref(false)
const myQuery = reactive({
  pageNum: 1,
  pageSize: 20,
  appName: '',
  sortField: 'createTime',
  sortOrder: 'descend',
})

const goodApps = ref<API.AppVO[]>([])
const goodTotal = ref(0)
const goodLoading = ref(false)
const goodQuery = reactive({
  pageNum: 1,
  pageSize: 20,
  appName: '',
  sortField: 'createTime',
  sortOrder: 'descend',
})

const goToLogin = () => {
  router.push({ path: '/user/login', query: { redirect: '/' } })
}

const handleCreate = async () => {
  const initPrompt = prompt.value.trim()
  if (!initPrompt || creating.value) {
    return
  }
  if (!loginUserStore.loginUser.id) {
    message.warning('登录后才能创建应用')
    goToLogin()
    return
  }

  creating.value = true
  try {
    const res = await addApp({ initPrompt })
    if (res.data.code !== 0 || !res.data.data) {
      message.error(res.data.message || '创建应用失败')
      return
    }
    prompt.value = ''
    await router.push({
      name: 'appChat',
      params: { id: res.data.data },
      query: { init: '1' },
    })
  } catch {
    message.error('创建应用失败，请稍后重试')
  } finally {
    creating.value = false
  }
}

const loadMyApps = async () => {
  if (!loginUserStore.loginUser.id) {
    myApps.value = []
    myTotal.value = 0
    return
  }
  myLoading.value = true
  try {
    const res = await listMyAppVoByPage({ ...myQuery })
    if (res.data.code === 0 && res.data.data) {
      myApps.value = res.data.data.records || []
      myTotal.value = Number(res.data.data.totalRow) || 0
    } else {
      message.error(res.data.message || '获取我的应用失败')
    }
  } catch {
    message.error('获取我的应用失败')
  } finally {
    myLoading.value = false
  }
}

const loadGoodApps = async () => {
  goodLoading.value = true
  try {
    const res = await listGoodAppVoByPage({ ...goodQuery })
    if (res.data.code === 0 && res.data.data) {
      goodApps.value = res.data.data.records || []
      goodTotal.value = Number(res.data.data.totalRow) || 0
    } else {
      message.error(res.data.message || '获取精选应用失败')
    }
  } catch {
    message.error('获取精选应用失败')
  } finally {
    goodLoading.value = false
  }
}

const searchMyApps = () => {
  myQuery.pageNum = 1
  loadMyApps()
}

const searchGoodApps = () => {
  goodQuery.pageNum = 1
  loadGoodApps()
}

const changeMyPage = (page: number) => {
  myQuery.pageNum = page
  loadMyApps()
}

const changeGoodPage = (page: number) => {
  goodQuery.pageNum = page
  loadGoodApps()
}

const openApp = (app: API.AppVO) => {
  router.push({ name: 'appChat', params: { id: app.id }, query: { preview: '1' } })
}

const editApp = (app: API.AppVO) => {
  if (!app.id) {
    message.error('应用 ID 不存在，无法编辑')
    return
  }
  router.push(`/app/edit/${encodeURIComponent(app.id)}`)
}

const deleteMyApp = (app: API.AppVO) => {
  Modal.confirm({
    title: '删除应用',
    content: `确定删除“${app.appName || '这个应用'}”吗？删除后无法恢复。`,
    okText: '删除',
    okType: 'danger',
    cancelText: '取消',
    async onOk() {
      try {
        const res = await deleteApp({ id: app.id })
        if (res.data.code !== 0) {
          message.error(res.data.message || '删除失败')
          return
        }
        message.success('删除成功')
        if (myApps.value.length === 1 && myQuery.pageNum > 1) {
          myQuery.pageNum -= 1
        }
        await Promise.all([loadMyApps(), loadGoodApps()])
      } catch {
        message.error('删除失败，请稍后重试')
      }
    },
  })
}

onMounted(() => {
  loadMyApps()
  loadGoodApps()
})
</script>

<style scoped>
.home-page {
  padding-bottom: 48px;
}

.hero {
  position: relative;
  margin: -24px -24px 0;
  overflow: hidden;
  border-bottom: 1px solid #e8ebf2;
  background:
    linear-gradient(180deg, rgba(240, 246, 255, 0.96), rgba(248, 250, 255, 0.9)),
    #f7f9ff;
}

.hero-content {
  position: relative;
  z-index: 1;
  width: min(920px, calc(100% - 48px));
  padding: 68px 0 76px;
  margin: 0 auto;
  text-align: center;
}

.hero-glow {
  position: absolute;
  width: 360px;
  height: 360px;
  border-radius: 50%;
  filter: blur(24px);
  opacity: 0.4;
}

.hero-glow--left {
  top: 40px;
  left: -120px;
  background: #c7ddff;
}

.hero-glow--right {
  right: -100px;
  bottom: -180px;
  background: #d8c9ff;
}

.hero-tag {
  padding: 4px 12px;
  color: #315ea8;
  border: 0;
  border-radius: 999px;
  background: #e4efff;
}

.hero h1 {
  max-width: 780px;
  margin: 18px auto 12px;
  color: #14203a;
  font-size: clamp(32px, 5vw, 50px);
  font-weight: 700;
  line-height: 1.25;
  letter-spacing: -1px;
}

.hero-subtitle {
  max-width: 660px;
  margin: 0 auto;
  color: #667085;
  font-size: 16px;
}

.prompt-box {
  padding: 8px;
  margin-top: 34px;
  text-align: left;
  border: 1px solid #d7e2f2;
  border-radius: 18px;
  background: #fff;
  box-shadow: 0 20px 50px rgba(48, 84, 150, 0.14);
}

.prompt-input {
  padding: 12px 14px;
  font-size: 15px;
  border: 0;
  box-shadow: none !important;
}

.prompt-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 6px 6px 2px 14px;
}

.prompt-footer > span {
  color: #98a2b3;
  font-size: 12px;
}

.prompt-footer :deep(.ant-btn) {
  min-width: 118px;
  border-radius: 10px;
}

.hero-points {
  display: flex;
  justify-content: center;
  gap: 28px;
  margin-top: 18px;
  color: #667085;
  font-size: 13px;
}

.hero-points span::before {
  display: inline-block;
  width: 6px;
  height: 6px;
  margin-right: 7px;
  vertical-align: 1px;
  border-radius: 50%;
  background: #1677ff;
  content: '';
}

.app-section {
  padding-top: 48px;
}

.featured-section {
  padding-top: 56px;
}

.section-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 20px;
}

.section-title-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.section-heading h2 {
  margin: 0;
  color: #172033;
  font-size: 24px;
  font-weight: 650;
}

.section-heading p {
  margin: 6px 0 0;
  color: #667085;
}

.section-search {
  width: 280px;
}

.app-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
}

.section-empty {
  padding: 48px 0;
  border: 1px dashed #d8deea;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.65);
}

.login-empty {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 28px;
  border: 1px dashed #cfd9e8;
  border-radius: 16px;
  background: #fff;
}

.login-empty > div:nth-child(2) {
  flex: 1;
}

.login-empty h3 {
  margin: 0 0 4px;
  color: #1d2939;
  font-size: 17px;
}

.login-empty p {
  margin: 0;
  color: #667085;
}

.empty-symbol {
  display: grid;
  width: 52px;
  height: 52px;
  place-items: center;
  color: #fff;
  font-weight: 700;
  border-radius: 15px;
  background: linear-gradient(145deg, #1677ff, #7651df);
}

.pagination-row {
  display: flex;
  justify-content: center;
  margin-top: 28px;
}

@media (max-width: 1100px) {
  .app-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 820px) {
  .app-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .section-heading {
    align-items: stretch;
    flex-direction: column;
  }

  .section-search {
    width: 100%;
  }
}

@media (max-width: 560px) {
  .hero-content {
    width: min(100% - 32px, 920px);
    padding: 48px 0 56px;
  }

  .hero-points {
    flex-wrap: wrap;
    gap: 10px 18px;
  }

  .app-grid {
    grid-template-columns: 1fr;
  }

  .prompt-footer {
    align-items: stretch;
    flex-direction: column;
  }

  .prompt-footer > span {
    padding-left: 4px;
  }

  .login-empty {
    align-items: flex-start;
    flex-wrap: wrap;
  }
}
</style>
