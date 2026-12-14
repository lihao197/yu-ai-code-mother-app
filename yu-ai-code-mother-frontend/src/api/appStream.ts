import { API_BASE_URL } from '@/request'

export interface ChatStreamHandlers {
  onMessage: (chunk: string) => void
  onDone?: () => void
  onError?: (error: Error) => void
}

interface ChatGenParams {
  appId: string
  message: string
}

interface SseFrame {
  event: string
  data: string
}

function parseFrame(frame: string): SseFrame | null {
  let event = 'message'
  const dataLines: string[] = []

  frame.split(/\r?\n/).forEach((rawLine) => {
    const line = rawLine.endsWith('\r') ? rawLine.slice(0, -1) : rawLine
    if (!line || line.startsWith(':')) {
      return
    }
    if (line.startsWith('event:')) {
      event = line.slice(6).trim() || 'message'
      return
    }
    if (line.startsWith('data:')) {
      dataLines.push(line.slice(5).replace(/^ /, ''))
    }
  })

  if (!dataLines.length && event === 'message') {
    return null
  }
  return { event, data: dataLines.join('\n') }
}

function extractChunk(data: string): string {
  if (!data) {
    return ''
  }
  try {
    const parsed = JSON.parse(data)
    if (typeof parsed === 'object' && parsed !== null && typeof parsed.d === 'string') {
      return parsed.d
    }
  } catch {
    // Some SSE errors are returned as plain text.
  }
  return data
}

async function parseErrorResponse(response: Response): Promise<Error> {
  const fallback = `请求失败（${response.status}）`
  let text = ''
  try {
    text = await response.text()
  } catch {
    return new Error(fallback)
  }
  if (!text) {
    return new Error(fallback)
  }
  try {
    const body = JSON.parse(text)
    if (body?.code === 40100) {
      return new Error('登录状态已失效，请重新登录')
    }
    return new Error(body?.message || fallback)
  } catch {
    return new Error(text || fallback)
  }
}

/**
 * 使用 Fetch 读取 text/event-stream。后端接口只支持 GET，因此提示词通过 query 参数传递。
 */
export async function streamChatGen(
  params: ChatGenParams,
  handlers: ChatStreamHandlers,
  signal?: AbortSignal,
): Promise<void> {
  const search = new URLSearchParams({
    appId: params.appId,
    message: params.message,
  })
  const response = await fetch(`${API_BASE_URL}/app/chat/gen/code?${search.toString()}`, {
    method: 'GET',
    credentials: 'include',
    headers: {
      Accept: 'text/event-stream',
    },
    signal,
  })

  if (!response.ok) {
    throw await parseErrorResponse(response)
  }
  if (!response.body) {
    throw new Error('浏览器不支持流式响应')
  }
  const contentType = response.headers.get('content-type') || ''
  if (!contentType.includes('text/event-stream')) {
    const text = await response.text()
    let body: { code?: number; message?: string } | undefined
    try {
      body = JSON.parse(text)
    } catch {
      throw new Error(text || '生成请求失败')
    }
    if (body?.code === 40100) {
      throw new Error('登录状态已失效，请重新登录')
    }
    throw new Error(body?.message || '生成请求失败')
  }

  const reader = response.body.getReader()
  const decoder = new TextDecoder('utf-8')
  let buffer = ''
  let receivedDone = false

  const dispatch = (frameText: string) => {
    const frame = parseFrame(frameText)
    if (!frame) {
      return
    }
    if (frame.event === 'done') {
      receivedDone = true
      handlers.onDone?.()
      return
    }
    if (frame.event === 'error') {
      throw new Error(extractChunk(frame.data) || '生成失败')
    }
    const chunk = extractChunk(frame.data)
    if (chunk) {
      handlers.onMessage(chunk)
    }
  }

  try {
    while (true) {
      const { value, done } = await reader.read()
      if (done) {
        break
      }
      buffer += decoder.decode(value, { stream: true })

      let boundary = buffer.match(/\r?\n\r?\n/)
      while (boundary?.index !== undefined) {
        const frame = buffer.slice(0, boundary.index)
        buffer = buffer.slice(boundary.index + boundary[0].length)
        dispatch(frame)
        boundary = buffer.match(/\r?\n\r?\n/)
      }
    }

    buffer += decoder.decode()
    if (buffer.trim()) {
      dispatch(buffer)
    }
    if (!receivedDone) {
      receivedDone = true
      handlers.onDone?.()
    }
  } catch (error) {
    if (signal?.aborted) {
      return
    }
    const streamError = error instanceof Error ? error : new Error('生成失败')
    handlers.onError?.(streamError)
    throw streamError
  } finally {
    reader.releaseLock()
  }
}
