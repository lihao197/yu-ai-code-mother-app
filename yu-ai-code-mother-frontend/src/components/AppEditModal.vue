<template>
  <a-modal
    :open="open"
    title="修改应用信息"
    :footer="null"
    :width="560"
    :destroy-on-close="true"
    @update:open="handleOpenChange"
  >
    <a-form
      ref="formRef"
      layout="vertical"
      :model="formState"
      :rules="rules"
    >
      <AppEditorFields
        v-model:app-name="formState.appName"
        v-model:cover="formState.cover"
        v-model:priority="formState.priority"
        v-model:tags="formState.tags"
        :admin-mode="adminMode"
      />

      <div class="modal-actions">
        <a-button @click="close">取消</a-button>
        <a-button type="primary" :loading="saving" @click="handleSave">保存修改</a-button>
      </div>
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
import { reactive, ref, watch } from 'vue'
import { message } from 'ant-design-vue'
import type { FormInstance } from 'ant-design-vue'
import { updateApp, updateAppByAdmin } from '@/api/appController'
import AppEditorFields from '@/components/AppEditorFields.vue'
import { normalizeAppTags } from '@/constants/appTags'

const props = defineProps<{
  open: boolean
  app?: API.AppVO
  adminMode?: boolean
}>()

const emit = defineEmits<{
  'update:open': [value: boolean]
  saved: [updates: Partial<API.AppVO>]
}>()

const formRef = ref<FormInstance>()
const saving = ref(false)
const formState = reactive({
  appName: '',
  cover: '',
  priority: 0 as number | undefined,
  tags: [] as string[],
})
const rules = {
  appName: [
    { required: true, message: '请输入应用名称', trigger: 'blur' },
    { max: 50, message: '应用名称不能超过 50 个字符', trigger: 'blur' },
  ],
}

const resetForm = () => {
  formState.appName = props.app?.appName || ''
  formState.cover = props.app?.cover || ''
  formState.priority = props.app?.priority ?? 0
  formState.tags = [...normalizeAppTags(props.app?.tags)]
}

const handleOpenChange = (value: boolean) => {
  emit('update:open', value)
}

const close = () => {
  emit('update:open', false)
}

const handleSave = async () => {
  if (!props.app?.id || saving.value) {
    return
  }

  try {
    await formRef.value?.validate()
    saving.value = true
    const appName = formState.appName.trim()
    const response = props.adminMode
      ? await updateAppByAdmin({
          id: props.app.id,
          appName,
          cover: formState.cover.trim(),
          priority: formState.priority ?? 0,
          tags: [...formState.tags],
        })
      : await updateApp({
          id: props.app.id,
          appName,
          tags: [...formState.tags],
        })

    if (response.data.code !== 0) {
      message.error(response.data.message || '保存失败')
      return
    }

    emit(
      'saved',
      props.adminMode
        ? {
            appName,
            cover: formState.cover.trim(),
            priority: formState.priority ?? 0,
            tags: [...formState.tags],
          }
        : { appName, tags: [...formState.tags] },
    )
    close()
    message.success('应用信息已更新')
  } catch (error) {
    if (error && typeof error === 'object' && 'errorFields' in error) {
      return
    }
    message.error('保存失败，请稍后重试')
  } finally {
    saving.value = false
  }
}

watch(
  () => props.open,
  (open) => {
    if (open) {
      resetForm()
    }
  },
  { immediate: true },
)
</script>

<style scoped>
.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 6px;
}
</style>
