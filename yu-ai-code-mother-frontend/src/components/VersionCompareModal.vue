<template>
  <a-modal
    :open="open"
    title="版本对比"
    :footer="null"
    :width="1120"
    centered
    :destroy-on-close="true"
    @update:open="handleOpenChange"
  >
    <div v-if="versionOptions.length < 2" class="empty-compare">
      <a-empty description="至少生成两个版本后才能进行版本对比" />
    </div>

    <template v-else>
      <div class="compare-controls">
        <div class="version-field">
          <span>基准版本</span>
          <a-select v-model:value="version1" :options="versionOptions" />
        </div>
        <span class="compare-vs">对比</span>
        <div class="version-field">
          <span>目标版本</span>
          <a-select v-model:value="version2" :options="versionOptions" />
        </div>
        <a-button type="primary" :loading="loading" @click="runCompare">开始对比</a-button>
      </div>

      <a-alert
        v-if="compared"
        class="compare-summary"
        type="info"
        show-icon
        :message="`V${comparedVersion1} → V${comparedVersion2}：新增 ${addedCount} 行，删除 ${removedCount} 行`"
      />

      <div v-if="loading" class="compare-loading">
        <a-spin size="large" />
        <span>正在加载版本内容…</span>
      </div>

      <div v-else-if="compared" class="diff-shell">
        <div class="diff-head">
          <div>V{{ comparedVersion1 }}</div>
          <div>V{{ comparedVersion2 }}</div>
        </div>
        <div class="diff-scroll">
          <div
            v-for="(row, index) in diffRows"
            :key="index"
            class="diff-row"
            :class="`diff-row--${row.type}`"
          >
            <div class="diff-cell" :class="{ 'diff-cell--removed': row.type === 'removed' }">
              <span class="line-number">{{ row.leftNumber ?? '' }}</span>
              <code>{{ row.left ?? '' }}</code>
            </div>
            <div class="diff-cell" :class="{ 'diff-cell--added': row.type === 'added' }">
              <span class="line-number">{{ row.rightNumber ?? '' }}</span>
              <code>{{ row.right ?? '' }}</code>
            </div>
          </div>
        </div>
      </div>
    </template>
  </a-modal>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { message } from 'ant-design-vue'
import { compareAppVersions } from '@/api/appController'

interface DiffRow {
  left?: string
  right?: string
  leftNumber?: number
  rightNumber?: number
  type: 'same' | 'changed' | 'removed' | 'added'
}

const props = defineProps<{
  open: boolean
  appId?: string
  latestVersion?: number
  currentVersion?: number
}>()

const emit = defineEmits<{
  'update:open': [value: boolean]
}>()

const loading = ref(false)
const compared = ref(false)
const version1 = ref<number>()
const version2 = ref<number>()
const comparedVersion1 = ref<number>()
const comparedVersion2 = ref<number>()
const content1 = ref('')
const content2 = ref('')

const latestVersion = computed(() => Math.max(props.latestVersion ?? 0, props.currentVersion ?? 0))
const versionOptions = computed(() =>
  Array.from({ length: latestVersion.value }, (_, index) => {
    const version = latestVersion.value - index
    return {
      value: version,
      label: `V${version}${version === props.currentVersion ? '（当前）' : ''}`,
    }
  }),
)

const splitLines = (content: string) => content.replace(/\r\n/g, '\n').split('\n')

const buildFallbackRows = (left: string[], right: string[]): DiffRow[] => {
  const rows: DiffRow[] = []
  const length = Math.max(left.length, right.length)
  for (let index = 0; index < length; index += 1) {
    const leftLine = left[index]
    const rightLine = right[index]
    if (leftLine === rightLine) {
      rows.push({
        left: leftLine,
        right: rightLine,
        leftNumber: index + 1,
        rightNumber: index + 1,
        type: 'same',
      })
    } else {
      rows.push({
        left: leftLine,
        right: rightLine,
        leftNumber: leftLine === undefined ? undefined : index + 1,
        rightNumber: rightLine === undefined ? undefined : index + 1,
        type: 'changed',
      })
    }
  }
  return rows
}

const buildDiffRows = (leftContent: string, rightContent: string): DiffRow[] => {
  const left = splitLines(leftContent)
  const right = splitLines(rightContent)
  const rows: DiffRow[] = []

  let prefix = 0
  while (prefix < left.length && prefix < right.length && left[prefix] === right[prefix]) {
    rows.push({
      left: left[prefix],
      right: right[prefix],
      leftNumber: prefix + 1,
      rightNumber: prefix + 1,
      type: 'same',
    })
    prefix += 1
  }

  let suffixLeft = left.length - 1
  let suffixRight = right.length - 1
  while (
    suffixLeft >= prefix &&
    suffixRight >= prefix &&
    left[suffixLeft] === right[suffixRight]
  ) {
    suffixLeft -= 1
    suffixRight -= 1
  }

  const middleLeft = left.slice(prefix, suffixLeft + 1)
  const middleRight = right.slice(prefix, suffixRight + 1)
  const cells = (middleLeft.length + 1) * (middleRight.length + 1)

  if (cells > 2_000_000) {
    rows.push(...buildFallbackRows(middleLeft, middleRight))
  } else {
    const dp = Array.from({ length: middleLeft.length + 1 }, () =>
      new Uint32Array(middleRight.length + 1),
    )
    for (let i = middleLeft.length - 1; i >= 0; i -= 1) {
      for (let j = middleRight.length - 1; j >= 0; j -= 1) {
        dp[i][j] =
          middleLeft[i] === middleRight[j]
            ? dp[i + 1][j + 1] + 1
            : Math.max(dp[i + 1][j], dp[i][j + 1])
      }
    }

    let i = 0
    let j = 0
    while (i < middleLeft.length || j < middleRight.length) {
      if (i < middleLeft.length && j < middleRight.length && middleLeft[i] === middleRight[j]) {
        rows.push({
          left: middleLeft[i],
          right: middleRight[j],
          leftNumber: prefix + i + 1,
          rightNumber: prefix + j + 1,
          type: 'same',
        })
        i += 1
        j += 1
      } else if (
        j < middleRight.length &&
        (i === middleLeft.length || dp[i][j + 1] >= dp[i + 1][j])
      ) {
        rows.push({
          right: middleRight[j],
          rightNumber: prefix + j + 1,
          type: 'added',
        })
        j += 1
      } else {
        rows.push({
          left: middleLeft[i],
          leftNumber: prefix + i + 1,
          type: 'removed',
        })
        i += 1
      }
    }
  }

  const suffixOffset = suffixLeft + 1
  const suffixRightOffset = suffixRight + 1
  for (let index = suffixOffset; index < left.length; index += 1) {
    const rightIndex = suffixRightOffset + (index - suffixOffset)
    rows.push({
      left: left[index],
      right: right[rightIndex],
      leftNumber: index + 1,
      rightNumber: rightIndex + 1,
      type: 'same',
    })
  }

  return rows
}

const diffRows = computed(() => buildDiffRows(content1.value, content2.value))
const addedCount = computed(
  () =>
    diffRows.value.filter(
      (row) => row.type === 'added' || (row.type === 'changed' && row.right !== undefined),
    ).length,
)
const removedCount = computed(
  () =>
    diffRows.value.filter(
      (row) => row.type === 'removed' || (row.type === 'changed' && row.left !== undefined),
    ).length,
)

const handleOpenChange = (value: boolean) => {
  emit('update:open', value)
}

const runCompare = async () => {
  if (!props.appId || !version1.value || !version2.value || loading.value) {
    return
  }
  if (version1.value === version2.value) {
    message.warning('请选择两个不同的版本')
    return
  }

  const requestedVersion1 = version1.value
  const requestedVersion2 = version2.value
  loading.value = true
  compared.value = false
  try {
    const response = await compareAppVersions({
      appId: props.appId,
      version1: requestedVersion1,
      version2: requestedVersion2,
    })
    if (response.data.code !== 0 || !response.data.data) {
      message.error(response.data.message || '版本对比失败')
      return
    }
    content1.value = response.data.data.content1 || ''
    content2.value = response.data.data.content2 || ''
    comparedVersion1.value = requestedVersion1
    comparedVersion2.value = requestedVersion2
    compared.value = true
  } catch {
    message.error('版本对比失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

watch(
  () => props.open,
  async (open) => {
    if (!open) {
      return
    }
    compared.value = false
    content1.value = ''
    content2.value = ''
    comparedVersion1.value = undefined
    comparedVersion2.value = undefined
    const latest = latestVersion.value
    const current = props.currentVersion && props.currentVersion > 0 ? props.currentVersion : latest
    version1.value = current > 1 && current === latest ? current - 1 : current
    version2.value =
      current < latest ? latest : version1.value && version1.value > 1 ? version1.value + 1 : current
    if (version1.value !== version2.value) {
      await runCompare()
    }
  },
)
</script>

<style scoped>
.empty-compare {
  padding: 48px 0;
}

.compare-controls {
  display: flex;
  align-items: flex-end;
  gap: 14px;
  padding: 4px 0 16px;
}

.version-field {
  display: flex;
  width: 190px;
  flex-direction: column;
  gap: 6px;
  color: #667085;
  font-size: 12px;
}

.compare-vs {
  padding-bottom: 7px;
  color: #98a2b3;
}

.compare-summary {
  margin-bottom: 12px;
}

.compare-loading {
  display: flex;
  min-height: 320px;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 12px;
  color: #667085;
}

.diff-shell {
  overflow: hidden;
  border: 1px solid #dfe5ef;
  border-radius: 10px;
}

.diff-head,
.diff-row {
  display: grid;
  min-width: 920px;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
}

.diff-head {
  color: #344054;
  font-weight: 600;
  background: #eef3fa;
}

.diff-head > div {
  padding: 9px 14px;
}

.diff-head > div + div {
  border-left: 1px solid #dfe5ef;
}

.diff-scroll {
  max-height: 520px;
  overflow: auto;
  background: #fff;
}

.diff-cell {
  display: flex;
  min-width: 0;
  color: #344054;
  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', monospace;
  font-size: 12px;
  line-height: 1.65;
}

.diff-cell + .diff-cell {
  border-left: 1px solid #e8edf4;
}

.line-number {
  flex: none;
  width: 48px;
  padding-right: 10px;
  color: #98a2b3;
  text-align: right;
  user-select: none;
  background: rgba(241, 244, 249, 0.75);
}

.diff-cell code {
  padding: 0 10px;
  white-space: pre;
  font-family: inherit;
}

.diff-cell--removed {
  color: #9f1c1c;
  background: #fff1f0;
}

.diff-cell--added {
  color: #146c43;
  background: #eefbf3;
}

.diff-row--changed .diff-cell {
  background: #fff9ed;
}

@media (max-width: 720px) {
  .compare-controls {
    align-items: stretch;
    flex-direction: column;
  }

  .version-field {
    width: 100%;
  }

  .compare-vs {
    display: none;
  }
}
</style>
