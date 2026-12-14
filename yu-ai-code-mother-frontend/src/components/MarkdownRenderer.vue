<template>
  <div class="markdown-body" v-html="renderedHtml"></div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{
  content: string
}>()

const escapeHtml = (value: string) =>
  value
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;')

const renderInline = (value: string) => {
  const inlineCodes: string[] = []
  let output = escapeHtml(value).replace(/`([^`\n]+)`/g, (_match, code: string) => {
    const token = `@@INLINE_CODE_${inlineCodes.length}@@`
    inlineCodes.push(`<code class="md-inline-code">${code}</code>`)
    return token
  })

  output = output
    .replace(/\*\*([^*\n]+)\*\*/g, '<strong>$1</strong>')
    .replace(/__([^_\n]+)__/g, '<strong>$1</strong>')
    .replace(/(^|[\s(])\*([^*\n]+)\*(?=$|[\s).,!?:;])/g, '$1<em>$2</em>')
    .replace(/(^|[\s(])_([^_\n]+)_(?=$|[\s).,!?:;])/g, '$1<em>$2</em>')
    .replace(/~~([^~\n]+)~~/g, '<del>$1</del>')
    .replace(
      /\[([^\]]+)\]\((https?:\/\/[^\s)]+)\)/g,
      '<a href="$2" target="_blank" rel="noopener noreferrer">$1</a>',
    )

  inlineCodes.forEach((code, index) => {
    output = output.replace(`@@INLINE_CODE_${index}@@`, code)
  })
  return output
}

const renderPlainText = (value: string) => {
  const lines = value.split(/\r?\n/)
  const html: string[] = []
  let paragraph: string[] = []
  let listType: 'ul' | 'ol' | null = null

  const flushParagraph = () => {
    if (!paragraph.length) {
      return
    }
    html.push(`<p>${paragraph.map(renderInline).join('<br>')}</p>`)
    paragraph = []
  }

  const closeList = () => {
    if (!listType) {
      return
    }
    html.push(`</${listType}>`)
    listType = null
  }

  lines.forEach((rawLine) => {
    const line = rawLine.trim()
    if (!line) {
      flushParagraph()
      closeList()
      return
    }

    const heading = line.match(/^(#{1,4})\s+(.+)$/)
    if (heading) {
      flushParagraph()
      closeList()
      const level = heading[1].length + 1
      html.push(`<h${level}>${renderInline(heading[2])}</h${level}>`)
      return
    }

    if (/^([-*_])\1{2,}$/.test(line)) {
      flushParagraph()
      closeList()
      html.push('<hr>')
      return
    }

    const quote = line.match(/^>\s?(.+)$/)
    if (quote) {
      flushParagraph()
      closeList()
      html.push(`<blockquote>${renderInline(quote[1])}</blockquote>`)
      return
    }

    const unordered = line.match(/^[-+*]\s+(.+)$/)
    if (unordered) {
      flushParagraph()
      if (listType !== 'ul') {
        closeList()
        html.push('<ul>')
        listType = 'ul'
      }
      html.push(`<li>${renderInline(unordered[1])}</li>`)
      return
    }

    const ordered = line.match(/^\d+\.\s+(.+)$/)
    if (ordered) {
      flushParagraph()
      if (listType !== 'ol') {
        closeList()
        html.push('<ol>')
        listType = 'ol'
      }
      html.push(`<li>${renderInline(ordered[1])}</li>`)
      return
    }

    closeList()
    paragraph.push(line)
  })

  flushParagraph()
  closeList()
  return html.join('')
}

const keywordGroups = {
  javascript: new Set([
    'async',
    'await',
    'break',
    'case',
    'catch',
    'class',
    'const',
    'continue',
    'default',
    'delete',
    'do',
    'else',
    'export',
    'extends',
    'finally',
    'for',
    'from',
    'function',
    'if',
    'import',
    'in',
    'instanceof',
    'interface',
    'let',
    'new',
    'of',
    'return',
    'static',
    'switch',
    'throw',
    'try',
    'type',
    'typeof',
    'var',
    'while',
    'yield',
  ]),
  python: new Set([
    'and',
    'as',
    'assert',
    'async',
    'await',
    'break',
    'class',
    'continue',
    'def',
    'del',
    'elif',
    'else',
    'except',
    'False',
    'finally',
    'for',
    'from',
    'global',
    'if',
    'import',
    'in',
    'is',
    'lambda',
    'None',
    'not',
    'or',
    'pass',
    'raise',
    'return',
    'True',
    'try',
    'while',
    'with',
    'yield',
  ]),
}

const highlightWithPattern = (
  code: string,
  pattern: RegExp,
  classify: (token: string) => string,
) => {
  let output = ''
  let lastIndex = 0
  pattern.lastIndex = 0
  let match: RegExpExecArray | null

  while ((match = pattern.exec(code))) {
    output += escapeHtml(code.slice(lastIndex, match.index))
    const token = match[0]
    output += `<span class="token ${classify(token)}">${escapeHtml(token)}</span>`
    lastIndex = match.index + token.length
  }
  return output + escapeHtml(code.slice(lastIndex))
}

const htmlCommentStart = '<' + '!--'
const htmlTokenPattern = new RegExp(
  `(${htmlCommentStart}[\\s\\S]*?-->|<\\/?[A-Za-z][^>]*>)`,
  'g',
)

const highlightCode = (code: string, language: string) => {
  const lang = language.toLowerCase()
  if (['js', 'jsx', 'ts', 'tsx', 'javascript', 'typescript'].includes(lang)) {
    const keywords = keywordGroups.javascript
    return highlightWithPattern(
      code,
      /(\/\*[\s\S]*?\*\/|\/\/[^\n]*|'(?:\\.|[^'\\])*'|"(?:\\.|[^"\\])*"|`(?:\\.|[^`\\])*`|\b[A-Za-z_$][\w$]*\b|\b\d+(?:\.\d+)?\b)/g,
      (token) => {
        if (token.startsWith('//') || token.startsWith('/*')) return 'token-comment'
        if (/^['"`]/.test(token)) return 'token-string'
        if (/^\d/.test(token)) return 'token-number'
        if (['true', 'false', 'null', 'undefined'].includes(token)) return 'token-literal'
        if (keywords.has(token)) return 'token-keyword'
        return 'token-plain'
      },
    )
  }

  if (['py', 'python'].includes(lang)) {
    const keywords = keywordGroups.python
    return highlightWithPattern(
      code,
      /(#[^\n]*|'(?:\\.|[^'\\])*'|"(?:\\.|[^"\\])*"|\b[A-Za-z_]\w*\b|\b\d+(?:\.\d+)?\b)/g,
      (token) => {
        if (token.startsWith('#')) return 'token-comment'
        if (/^['"]/.test(token)) return 'token-string'
        if (/^\d/.test(token)) return 'token-number'
        if (['True', 'False', 'None'].includes(token)) return 'token-literal'
        if (keywords.has(token)) return 'token-keyword'
        return 'token-plain'
      },
    )
  }

  if (['html', 'xml', 'vue'].includes(lang)) {
    return highlightWithPattern(
      code,
      htmlTokenPattern,
      (token) => {
        if (token.startsWith(htmlCommentStart)) return 'token-comment'
        return 'token-tag'
      },
    )
  }

  if (['css', 'scss', 'less'].includes(lang)) {
    return highlightWithPattern(
      code,
      /(\/\*[\s\S]*?\*\/|"(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*'|#[0-9a-fA-F]{3,8}\b|[-\w]+(?=\s*:)|\b\d+(?:\.\d+)?(?:px|rem|em|%|vh|vw|s|ms)?\b)/g,
      (token) => {
        if (token.startsWith('/*')) return 'token-comment'
        if (/^['"]/.test(token)) return 'token-string'
        if (token.startsWith('#')) return 'token-number'
        if (/^\d/.test(token)) return 'token-number'
        return 'token-property'
      },
    )
  }

  if (['json', 'jsonc'].includes(lang)) {
    return highlightWithPattern(
      code,
      /("(?:\\.|[^"\\])*"(?=\s*:)|"(?:\\.|[^"\\])*"|\b(?:true|false|null)\b|-?\b\d+(?:\.\d+)?(?:e[+-]?\d+)?\b)/gi,
      (token) => {
        if (/^"(?:\\.|[^"\\])*"$/.test(token)) return 'token-key'
        if (/^"/.test(token)) return 'token-string'
        if (/^(true|false|null)$/i.test(token)) return 'token-literal'
        return 'token-number'
      },
    )
  }

  return escapeHtml(code)
}

const renderCodeBlock = (code: string, language: string) => {
  const label = language || 'text'
  return `<div class="md-code-block"><div class="md-code-header"><span>${escapeHtml(label)}</span></div><pre><code>${highlightCode(code, language)}</code></pre></div>`
}

const renderMarkdown = (content: string) => {
  if (!content) {
    return '<p class="md-thinking">正在思考…</p>'
  }

  let remaining = content
  const html: string[] = []
  while (remaining) {
    const fenceStart = remaining.indexOf('```')
    if (fenceStart === -1) {
      html.push(renderPlainText(remaining))
      break
    }

    html.push(renderPlainText(remaining.slice(0, fenceStart)))
    const afterFence = remaining.slice(fenceStart + 3)
    const firstLineBreak = afterFence.indexOf('\n')
    const language =
      firstLineBreak === -1 ? afterFence.trim() : afterFence.slice(0, firstLineBreak).trim()
    const codeStart = firstLineBreak === -1 ? afterFence.length : firstLineBreak + 1
    const codeAndRest = afterFence.slice(codeStart)
    const fenceEnd = codeAndRest.indexOf('```')
    const code = fenceEnd === -1 ? codeAndRest : codeAndRest.slice(0, fenceEnd)

    html.push(renderCodeBlock(code.replace(/\n$/, ''), language))
    if (fenceEnd === -1) {
      break
    }
    remaining = codeAndRest.slice(fenceEnd + 3).replace(/^\r?\n/, '')
  }

  return html.join('')
}

const renderedHtml = computed(() => renderMarkdown(props.content))
</script>

<style scoped>
.markdown-body {
  max-width: 100%;
  overflow-wrap: anywhere;
  color: inherit;
  font-size: 13px;
  line-height: 1.75;
}

.markdown-body :deep(p) {
  margin: 0 0 10px;
}

.markdown-body :deep(p:last-child) {
  margin-bottom: 0;
}

.markdown-body :deep(h2),
.markdown-body :deep(h3),
.markdown-body :deep(h4),
.markdown-body :deep(h5) {
  margin: 14px 0 8px;
  color: #1d2939;
  font-weight: 650;
  line-height: 1.45;
}

.markdown-body :deep(h2) {
  font-size: 18px;
}

.markdown-body :deep(h3) {
  font-size: 16px;
}

.markdown-body :deep(h4),
.markdown-body :deep(h5) {
  font-size: 14px;
}

.markdown-body :deep(strong) {
  color: #1d2939;
  font-weight: 700;
}

.markdown-body :deep(em) {
  font-style: italic;
}

.markdown-body :deep(ul),
.markdown-body :deep(ol) {
  margin: 8px 0 12px;
  padding-left: 22px;
}

.markdown-body :deep(li) {
  margin: 3px 0;
}

.markdown-body :deep(blockquote) {
  padding: 7px 12px;
  margin: 10px 0;
  color: #667085;
  border-left: 3px solid #bed3f8;
  background: #f3f7ff;
}

.markdown-body :deep(a) {
  color: #1677ff;
  text-decoration: underline;
}

.markdown-body :deep(.md-inline-code) {
  padding: 2px 5px;
  color: #a23065;
  border: 1px solid #ead7e2;
  border-radius: 5px;
  background: #fff4f9;
  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', monospace;
  font-size: 12px;
}

.markdown-body :deep(.md-code-block) {
  margin: 10px 0 14px;
  overflow: hidden;
  border: 1px solid #29364d;
  border-radius: 10px;
  background: #111827;
}

.markdown-body :deep(.md-code-header) {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 6px 12px;
  color: #9ca9c2;
  font-size: 11px;
  border-bottom: 1px solid #29364d;
  background: #182235;
}

.markdown-body :deep(pre) {
  max-height: 440px;
  padding: 14px;
  margin: 0;
  overflow: auto;
  color: #d7e1f5;
  white-space: pre;
  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', monospace;
  font-size: 12px;
  line-height: 1.65;
}

.markdown-body :deep(.token-keyword) {
  color: #c792ea;
}

.markdown-body :deep(.token-string) {
  color: #a5d6a7;
}

.markdown-body :deep(.token-number) {
  color: #f8c77e;
}

.markdown-body :deep(.token-comment) {
  color: #73829c;
  font-style: italic;
}

.markdown-body :deep(.token-literal) {
  color: #7dd3fc;
}

.markdown-body :deep(.token-tag) {
  color: #7dd3fc;
}

.markdown-body :deep(.token-property) {
  color: #c792ea;
}

.markdown-body :deep(.token-key) {
  color: #7dd3fc;
}

.markdown-body :deep(.token-plain) {
  color: #d7e1f5;
}

.markdown-body :deep(.md-thinking) {
  color: #98a2b3;
  font-style: italic;
}
</style>
