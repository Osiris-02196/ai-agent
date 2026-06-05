<template>
  <div class="chat-container">
    <!-- 顶部导航栏 -->
    <header class="chat-header">
      <button class="back-btn" @click="goHome">← 返回</button>
      <div class="header-info">
        <span class="header-icon">💕</span>
        <span class="header-title">AI 恋爱大师</span>
      </div>
      <span class="chat-id-label">会话: {{ chatId }}</span>
    </header>

    <!-- 聊天消息区域 -->
    <div class="messages" ref="messagesRef">
      <div v-for="(msg, i) in messages" :key="i" :class="['message-row', msg.role]">
        <!-- AI 消息 -->
        <template v-if="msg.role === 'ai'">
          <div class="avatar ai-avatar">💕</div>
          <div class="bubble ai-bubble">
            <div class="sender">恋爱大师</div>
            <div class="content" v-html="renderContent(msg.content)"></div>
          </div>
        </template>

        <!-- 用户消息 -->
        <template v-else>
          <div class="bubble user-bubble">
            <div class="content">{{ msg.content }}</div>
          </div>
          <div class="avatar user-avatar">👤</div>
        </template>
      </div>

      <!-- 加载中状态 -->
      <div v-if="loading" class="message-row ai">
        <div class="avatar ai-avatar">💕</div>
        <div class="bubble ai-bubble">
          <div class="sender">恋爱大师</div>
          <div class="content thinking">
            <span class="dot">.</span><span class="dot">.</span><span class="dot">.</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部输入区域 -->
    <div class="input-area">
      <textarea
        ref="textareaRef"
        v-model="inputMessage"
        @keydown.enter.prevent="sendMessage"
        placeholder="请输入你关于恋爱的问题..."
        rows="1"
        :disabled="loading"
      ></textarea>
      <button
        class="send-btn"
        @click="sendMessage"
        :disabled="loading || !inputMessage.trim()"
      >
        发送
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

// 状态
const messages = ref([])
const inputMessage = ref('')
const loading = ref(false)
const messagesRef = ref(null)
const textareaRef = ref(null)
const chatId = ref('')
let abortController = null

// 生成唯一会话 ID
function generateChatId() {
  const ts = Date.now().toString(36)
  const rand = Math.random().toString(36).substring(2, 8)
  return `love_${ts}_${rand}`
}

// 滚动到底部
async function scrollToBottom() {
  await nextTick()
  if (messagesRef.value) {
    messagesRef.value.scrollTop = messagesRef.value.scrollHeight
  }
}

// 渲染内容（换行转 br）
function renderContent(text) {
  if (!text) return ''
  return text.replace(/\n/g, '<br>')
}

// 返回主页
function goHome() {
  if (abortController) abortController.abort()
  router.push('/')
}

// 发送消息
async function sendMessage() {
  const text = inputMessage.value.trim()
  if (!text || loading.value) return

  // 添加用户消息
  messages.value.push({ role: 'user', content: text })
  inputMessage.value = ''

  // 自动调整 textarea 高度
  if (textareaRef.value) {
    textareaRef.value.style.height = 'auto'
  }

  // 添加 AI 空消息占位
  loading.value = true
  messages.value.push({ role: 'ai', content: '' })
  await scrollToBottom()

  // 发起 SSE 请求
  abortController = new AbortController()
  const url = `/api/ai/love_app/chat/sse?message=${encodeURIComponent(text)}&chatId=${encodeURIComponent(chatId.value)}`

  try {
    const response = await fetch(url, { signal: abortController.signal })
    if (!response.ok) throw new Error(`HTTP ${response.status}`)

    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''
    let lastMessage = messages.value[messages.value.length - 1]

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      buffer = lines.pop() || ''

      for (const line of lines) {
        const trimmed = line.trim()
        if (!trimmed.startsWith('data:')) continue

        const data = trimmed.slice(5).trim()
        if (!data || data === '[DONE]') continue

        // 更新 AI 回复内容
        if (lastMessage && lastMessage.role === 'ai') {
          lastMessage.content += data
        }
        await scrollToBottom()
      }
    }

    // 处理剩余的 buffer
    if (buffer.startsWith('data:')) {
      const data = buffer.slice(5).trim()
      if (data && data !== '[DONE]') {
        const aiMsg = messages.value[messages.value.length - 1]
        if (aiMsg && aiMsg.role === 'ai') {
          aiMsg.content += data
        }
        await scrollToBottom()
      }
    }
  } catch (err) {
    if (err.name === 'AbortError') return
    console.error('SSE 请求失败:', err)
    const aiMsg = messages.value[messages.value.length - 1]
    if (aiMsg && aiMsg.role === 'ai') {
      aiMsg.content = '抱歉，连接失败，请稍后重试。'
    }
    await scrollToBottom()
  } finally {
    loading.value = false
    await scrollToBottom()
  }
}

// 进入页面时初始化
onMounted(() => {
  chatId.value = generateChatId()
  messages.value.push({
    role: 'ai',
    content: '你好！我是恋爱大师 💕，有什么恋爱问题都可以问我～',
  })
})

// 离开页面时中止请求
onUnmounted(() => {
  if (abortController) abortController.abort()
})
</script>

<style scoped>
/* 整体容器 */
.chat-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  max-width: 860px;
  margin: 0 auto;
  background: #ffffff;
  box-shadow: 0 0 40px rgba(0, 0, 0, 0.06);
}

/* 顶部导航栏 */
.chat-header {
  display: flex;
  align-items: center;
  padding: 14px 20px;
  border-bottom: 1px solid #f0f0f0;
  background: #fff;
  gap: 12px;
  flex-shrink: 0;
}

.back-btn {
  padding: 6px 14px;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  background: white;
  cursor: pointer;
  font-size: 14px;
  color: #555;
  transition: all 0.2s;
}

.back-btn:hover {
  background: #f5f5f5;
  border-color: #d0d0d0;
}

.header-info {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-icon {
  font-size: 22px;
}

.header-title {
  font-size: 17px;
  font-weight: 600;
  color: #1a1a1a;
}

.chat-id-label {
  font-size: 11px;
  color: #bbb;
  font-family: monospace;
}

/* 消息列表 */
.messages {
  flex: 1;
  overflow-y: auto;
  padding: 24px 20px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  background: #fafafa;
}

/* 消息行 */
.message-row {
  display: flex;
  gap: 10px;
  max-width: 78%;
  align-items: flex-start;
}

.message-row.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message-row.ai {
  align-self: flex-start;
}

/* 头像 */
.avatar {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}

.ai-avatar {
  background: linear-gradient(135deg, #fce4ec, #f8bbd0);
}

.user-avatar {
  background: linear-gradient(135deg, #e3f2fd, #bbdefb);
}

/* 气泡 */
.bubble {
  padding: 12px 16px;
  border-radius: 16px;
  line-height: 1.65;
  font-size: 14px;
  word-break: break-word;
}

.ai-bubble {
  background: white;
  color: #333;
  border-bottom-left-radius: 4px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.user-bubble {
  background: #1976d2;
  color: white;
  border-bottom-right-radius: 4px;
}

.sender {
  font-size: 11px;
  color: #e91e63;
  margin-bottom: 4px;
  font-weight: 500;
}

.message-row.user .sender {
  display: none;
}

.content {
  white-space: pre-wrap;
}

/* 加载动画 */
.thinking {
  color: #999;
  font-size: 20px;
  line-height: 1;
}

.dot {
  animation: blink 1.4s infinite both;
  font-size: 24px;
}

.dot:nth-child(2) {
  animation-delay: 0.2s;
}

.dot:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes blink {
  0%, 80%, 100% { opacity: 0; }
  40% { opacity: 1; }
}

/* 输入区域 */
.input-area {
  display: flex;
  gap: 10px;
  padding: 14px 20px 20px;
  border-top: 1px solid #f0f0f0;
  background: white;
  flex-shrink: 0;
  align-items: flex-end;
}

textarea {
  flex: 1;
  padding: 10px 14px;
  border: 1px solid #e0e0e0;
  border-radius: 10px;
  resize: none;
  font-size: 14px;
  outline: none;
  font-family: inherit;
  line-height: 1.5;
  max-height: 120px;
  transition: border-color 0.2s;
}

textarea:focus {
  border-color: #1976d2;
}

textarea:disabled {
  background: #f9f9f9;
}

.send-btn {
  padding: 10px 28px;
  background: #1976d2;
  color: white;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: background 0.2s;
  white-space: nowrap;
}

.send-btn:hover:not(:disabled) {
  background: #1565c0;
}

.send-btn:disabled {
  background: #c0c0c0;
  cursor: not-allowed;
}
</style>
