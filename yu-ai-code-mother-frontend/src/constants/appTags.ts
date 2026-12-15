export const MAX_APP_TAGS = 5
export const MAX_APP_TAG_LENGTH = 12

export const RECOMMENDED_APP_TAGS = [
  '个人博客',
  '作品集',
  '企业官网',
  '电商商城',
  '学习工具',
  '生活服务',
  '数据展示',
  '游戏娱乐',
]

const splitTagString = (value: string): string[] => {
  const trimmed = value.trim()
  if (!trimmed) {
    return []
  }
  if (trimmed.startsWith('[')) {
    try {
      const parsed = JSON.parse(trimmed)
      if (Array.isArray(parsed)) {
        return parsed.map((item) => String(item))
      }
    } catch {
      // 不是 JSON 时继续按逗号分隔字符串解析
    }
  }
  return trimmed.split(/[,，]/)
}

export function normalizeAppTags(value: unknown): string[] {
  let rawTags: unknown[] = []
  if (Array.isArray(value)) {
    rawTags = value
  } else if (typeof value === 'string') {
    rawTags = splitTagString(value)
  }

  const result: string[] = []
  rawTags.forEach((item) => {
    if (typeof item !== 'string') {
      return
    }
    const fragments = item.split(/[,，]/)
    fragments.forEach((fragment) => {
      const tag = fragment.trim()
      if (tag && !result.includes(tag) && result.length < MAX_APP_TAGS) {
        result.push(tag)
      }
    })
  })
  return result
}

export function normalizeTagOptions(value: unknown): string[] {
  const rawTags = Array.isArray(value)
    ? value
    : typeof value === 'string'
      ? value.split(/[,，]/)
      : []
  return Array.from(
    new Set(
      rawTags
        .map((item) => (typeof item === 'string' ? item.trim() : ''))
        .filter(Boolean),
    ),
  )
}

export function validateTagDraft(values: string[]): {
  tags: string[]
  rejected: string[]
} {
  const tags: string[] = []
  const rejected: string[] = []

  values.forEach((value) => {
    const tag = value.trim()
    if (
      !tag ||
      tag.length > MAX_APP_TAG_LENGTH ||
      tags.includes(tag) ||
      tags.length >= MAX_APP_TAGS
    ) {
      if (tag && !tags.includes(tag)) {
        rejected.push(tag)
      }
      return
    }
    tags.push(tag)
  })

  return { tags, rejected }
}
