<script setup>
import { ref, onMounted, nextTick } from "vue"
import { api } from "../api/index.js"

const messages = ref([])
const input = ref("")
const sending = ref(false)
const chatEnd = ref(null)

onMounted(() => {
  const saved = localStorage.getItem("chat_messages")
  if (saved) {
    try { messages.value = JSON.parse(saved) } catch {}
  }
  scrollToBottom()
})

function scrollToBottom() {
  nextTick(() => {
    if (chatEnd.value) chatEnd.value.scrollIntoView({ behavior: "smooth" })
  })
}

function saveMessages() {
  localStorage.setItem("chat_messages", JSON.stringify(messages.value.slice(-100)))
}

async function send() {
  const text = input.value.trim()
  if (!text || sending.value) return
  input.value = ""
  messages.value.push({ role: "user", content: text })
  scrollToBottom()

  sending.value = true
  try {
    const res = await api.chatSend(messages.value.map(m => ({ role: m.role, content: m.content })))
    const data = await res.json()
    if (data.success && data.data?.reply) {
      messages.value.push({ role: "assistant", content: data.data.reply })
    } else {
      messages.value.push({ role: "assistant", content: data.message || "AI 服务暂时不可用" })
    }
    saveMessages()
  } catch (e) {
    messages.value.push({ role: "assistant", content: "网络错误: " + e.message })
  }
  sending.value = false
  scrollToBottom()
}

function clearChat() {
  if (!confirm("确认清除所有聊天记录？")) return
  messages.value = []
  saveMessages()
}

function handleKeydown(e) {
  if (e.key === "Enter" && !e.shiftKey) {
    e.preventDefault()
    send()
  }
}
</script>

<template>
  <div class="max-w-3xl mx-auto px-4 pt-4 md:pt-6 pb-4 md:pb-10 flex flex-col h-[calc(100dvh-8rem)] md:h-[calc(100vh-8rem)]">
    <!-- Header -->
    <div class="flex items-center justify-between mb-3 shrink-0">
      <div class="min-w-0">
        <h1 class="text-xl md:text-3xl font-bold text-slate-800 truncate">AI 会话</h1>
        <p class="text-slate-500 text-xs md:text-sm mt-0.5">智能对话助手</p>
      </div>
      <button @click="clearChat" class="text-xs md:text-sm text-slate-500 hover:text-red-500 bg-white border border-slate-200 px-3 py-1.5 rounded-lg transition-colors shrink-0 ml-2">
        清除对话
      </button>
    </div>

    <!-- Chat Messages -->
    <div class="flex-1 overflow-y-auto space-y-3 mb-3 pr-1.5 scroll-smooth">
      <div v-if="messages.length === 0" class="text-center py-16">
        <div class="text-4xl md:text-5xl mb-4">🤖</div>
        <p class="text-slate-400 text-sm md:text-base">开始与 AI 对话吧</p>
        <p class="text-xs text-slate-300 mt-1">输入问题，按 Enter 发送</p>
      </div>
      <div v-for="(msg, i) in messages" :key="i"
        class="flex gap-2 md:gap-3"
        :class="msg.role === 'user' ? 'justify-end' : 'justify-start'">
        <!-- Assistant Avatar -->
        <div v-if="msg.role === 'assistant'"
          class="w-7 h-7 md:w-9 md:h-9 rounded-xl bg-gradient-to-br from-blue-500 to-indigo-600 flex items-center justify-center text-xs md:text-sm shrink-0 shadow-sm self-end">
          <span class="text-white">🤖</span>
        </div>
        <!-- Bubble -->
        <div class="max-w-[85%] md:max-w-[70%]"
          :class="msg.role === 'user' ? 'order-1' : 'order-2'">
          <div class="px-3 py-2.5 md:px-4 md:py-3 rounded-2xl text-sm leading-relaxed whitespace-pre-wrap break-words"
            :class="msg.role === 'user'
              ? 'bg-gradient-to-r from-blue-600 to-indigo-600 text-white shadow-sm rounded-br-md'
              : 'bg-white border border-slate-200 text-slate-700 shadow-sm rounded-bl-md'">
            {{ msg.content }}
          </div>
        </div>
        <!-- User Avatar -->
        <div v-if="msg.role === 'user'"
          class="w-7 h-7 md:w-9 md:h-9 rounded-xl bg-slate-200 flex items-center justify-center text-xs md:text-sm shrink-0 self-end order-2">
          <span class="text-slate-600">👤</span>
        </div>
      </div>
      <!-- Loading -->
      <div v-if="sending" class="flex gap-2 md:gap-3 justify-start">
        <div class="w-7 h-7 md:w-9 md:h-9 rounded-xl bg-gradient-to-br from-blue-500 to-indigo-600 flex items-center justify-center text-xs md:text-sm shrink-0 shadow-sm">
          <span class="text-white">🤖</span>
        </div>
        <div class="bg-white border border-slate-200 rounded-2xl rounded-bl-md px-4 py-2.5 md:px-5 md:py-3 shadow-sm">
          <div class="flex gap-1.5">
            <span class="w-1.5 h-1.5 md:w-2 md:h-2 bg-blue-400 rounded-full animate-bounce" style="animation-delay:0ms"></span>
            <span class="w-1.5 h-1.5 md:w-2 md:h-2 bg-blue-500 rounded-full animate-bounce" style="animation-delay:150ms"></span>
            <span class="w-1.5 h-1.5 md:w-2 md:h-2 bg-blue-600 rounded-full animate-bounce" style="animation-delay:300ms"></span>
          </div>
        </div>
      </div>
      <div ref="chatEnd"></div>
    </div>

    <!-- Input -->
    <div class="bg-white/95 backdrop-blur-sm border border-slate-200 rounded-xl md:rounded-2xl p-1.5 md:p-2 shadow-sm shrink-0">
      <div class="flex items-end gap-1.5 md:gap-2">
        <textarea v-model="input" @keydown="handleKeydown" :disabled="sending" rows="1"
          placeholder="输入消息..."
          class="flex-1 bg-transparent border-0 outline-none resize-none px-2.5 md:px-3 py-2 text-sm md:text-base text-slate-700 placeholder-slate-400 max-h-28 md:max-h-32 leading-relaxed"
          @input="$el.style.height = 'auto'; $el.style.height = Math.min($el.scrollHeight, 128) + 'px'"></textarea>
        <button @click="send" :disabled="sending || !input.trim()"
          class="bg-gradient-to-r from-blue-600 to-indigo-600 text-white px-3.5 py-2 md:px-4 md:py-2.5 rounded-lg md:rounded-xl text-sm font-medium hover:from-blue-700 hover:to-indigo-700 disabled:opacity-40 transition-all shrink-0 shadow-sm min-h-[38px] md:min-h-[44px]">
          {{ sending ? "..." : "发送" }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.scroll-smooth { scroll-behavior: smooth; }
textarea::-webkit-scrollbar { width: 4px; }
textarea::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 2px; }
</style>