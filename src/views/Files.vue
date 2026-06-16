<script setup>
import { ref, computed, onMounted } from "vue"
import { api } from "../api/index.js"

const files = ref([])
const uploading = ref(false)
const shared = ref(true)
const selected = ref(new Set())
const error = ref("")
const searchQuery = ref("")
const page = ref(1)
const pageSize = 10

onMounted(() => { selected.value.clear(); loadFiles() })

async function loadFiles() {
  try {
    const res = await api.getFiles()
    files.value = res.data || []
  } catch (e) { error.value = e.message }
}

const filteredFiles = computed(() => {
  const q = searchQuery.value.toLowerCase().trim()
  if (!q) return files.value
  return files.value.filter(f =>
    f.originalName.toLowerCase().includes(q) ||
    (f.user?.username || "").toLowerCase().includes(q)
  )
})
const pagedFiles = computed(() => {
  const list = filteredFiles.value
  const start = (page.value - 1) * pageSize
  return list.slice(start, start + pageSize)
})
const totalPages = computed(() => Math.ceil(filteredFiles.value.length / pageSize) || 1)

function resetPage() { page.value = 1 }

async function upload(e) {
  const file = e.target.files[0]
  if (!file) return

  // 前端同名检查
  const dup = files.value.find(f => f.originalName === file.name)
  if (dup) {
    error.value = "同名文件已存在，请重命名后上传"
    e.target.value = ""
    return
  }

  uploading.value = true
  error.value = ""
  try {
    await api.uploadFile(file, shared.value)
    await loadFiles()
  } catch (e) { error.value = e.message }
  finally { uploading.value = false; e.target.value = "" }
}

function toggleSelect(id) {
  const s = new Set(selected.value)
  if (s.has(id)) s.delete(id); else s.add(id)
  selected.value = s
}
function toggleAll() {
  if (selected.value.size === files.value.length) selected.value = new Set()
  else selected.value = new Set(files.value.map(f => f.id))
}
async function remove(id) {
  if (!confirm("确认删除？")) return
  try { await api.deleteFile(id); selected.value.delete(id); await loadFiles() }
  catch (e) { error.value = e.message }
}
async function removeSelected() {
  if (selected.value.size === 0) return
  if (!confirm("确认删除选中的 " + selected.value.size + " 个文件？")) return
  try { await api.deleteFiles(Array.from(selected.value)); selected.value.clear(); await loadFiles() }
  catch (e) { error.value = e.message }
}

function formatSize(bytes) {
  if (!bytes) return "0 B"
  const units = ["B", "KB", "MB", "GB"]
  let i = 0; let size = bytes
  while (size >= 1024 && i < units.length - 1) { size /= 1024; i++ }
  return size.toFixed(1) + " " + units[i]
}
function formatDate(dateStr) { return new Date(dateStr).toLocaleString("zh-CN") }
</script>

<template>
  <div class="max-w-4xl mx-auto px-4 py-6 md:py-10">
    <div class="flex items-center justify-between mb-8">
      <div>
        <h1 class="text-2xl md:text-3xl font-bold text-slate-800">文件管理</h1>
        <p class="text-slate-500 text-sm mt-1">上传、下载和管理你的文件</p>
      </div>
    </div>

    <div class="relative mb-4">
      <input v-model="searchQuery" @input="resetPage" placeholder="搜索文件名..." class="w-full border border-slate-300 rounded-xl px-4 py-3 pl-10 text-sm outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-all bg-white" />
      <span class="absolute left-3.5 top-1/2 -translate-y-1/2 text-slate-400 text-base">🔍</span>
    </div>

    <div class="bg-white rounded-2xl border border-slate-200 p-5 mb-6">
      <div class="flex items-center justify-between mb-4">
        <div class="flex items-center gap-3">
          <label class="relative inline-flex items-center cursor-pointer">
            <input type="checkbox" v-model="shared" class="sr-only peer" />
            <div class="w-10 h-5 bg-slate-300 rounded-full peer peer-checked:bg-blue-600 transition-colors"></div>
            <div class="absolute left-0.5 top-0.5 w-4 h-4 bg-white rounded-full shadow peer-checked:translate-x-5 transition-transform"></div>
          </label>
          <span class="text-sm font-medium text-slate-700">{{ shared ? "公开" : "私有" }}</span>
        </div>
      </div>
      <label class="flex flex-col items-center justify-center gap-2 border-2 border-dashed border-slate-300 rounded-xl p-8 cursor-pointer hover:border-blue-400 hover:bg-blue-50/30 transition-all">
        <input type="file" @change="upload" class="hidden" :disabled="uploading" />
        <span class="text-3xl">📤</span>
        <span class="text-slate-600 font-medium">{{ uploading ? "上传中..." : "点击上传文件" }}</span>
        <span class="text-xs text-slate-400">支持任意格式，单文件最大 50MB</span>
      </label>
    </div>

    <div v-if="selected.size > 0" class="bg-blue-50 border border-blue-200 rounded-xl px-5 py-3 mb-4 flex items-center justify-between">
      <span class="text-sm text-blue-700 font-medium">已选择 {{ selected.size }} 个文件</span>
      <div class="flex gap-2">
        <button @click="selected = new Set()" class="text-sm text-slate-600 hover:text-slate-800 bg-white px-3 py-1.5 rounded-lg border border-slate-200">取消</button>
        <button @click="api.downloadFiles(Array.from(selected))" class="text-sm bg-blue-500 text-white px-3 py-1.5 rounded-lg hover:bg-blue-600">批量下载</button>
        <button @click="removeSelected" class="text-sm bg-red-500 text-white px-3 py-1.5 rounded-lg hover:bg-red-600">批量删除</button>
      </div>
    </div>

    <p v-if="error" class="text-red-500 text-sm mb-4 bg-red-50 p-3 rounded-lg">{{ error }}</p>

    <div v-if="files.length === 0 && !searchQuery" class="text-center py-16 bg-white/60 rounded-2xl border border-dashed border-slate-300">
      <div class="text-5xl mb-4">📁</div>
      <p class="text-slate-500">暂无文件，点击上方上传</p>
    </div>
    <div v-else-if="filteredFiles.length === 0" class="text-center py-12 bg-white/60 rounded-2xl border border-dashed border-slate-300">
      <div class="text-4xl mb-3">🔍</div>
      <p class="text-slate-400">未找到匹配的文件</p>
    </div>

    <div v-else class="bg-white rounded-2xl border border-slate-200 divide-y divide-slate-100">
      <div class="flex items-center gap-3 px-4 py-2 bg-slate-50 border-b border-slate-100">
        <input type="checkbox" :checked="files.length > 0 && selected.size === files.length" @change="toggleAll" class="w-4 h-4 text-blue-600 rounded accent-blue-600" />
        <span class="text-xs text-slate-500 font-medium">全选 ({{ filteredFiles.length }} 项)</span>
      </div>
      <div v-for="f in pagedFiles" :key="f.id"
        class="flex items-center gap-3 px-4 py-3 hover:bg-slate-50 transition-colors group"
        :class="{ 'bg-blue-50/50': selected.has(f.id) }">
        <input type="checkbox" :checked="selected.has(f.id)" @change="toggleSelect(f.id)" class="w-4 h-4 text-blue-600 rounded shrink-0 accent-blue-600" />
        <span class="text-xl shrink-0">📄</span>
        <div class="flex-1 min-w-0">
          <div class="flex items-center gap-2">
            <p class="font-medium text-slate-800 truncate">{{ f.originalName }}</p>
            <span class="text-xs px-2 py-0.5 rounded-full shrink-0" :class="f.shared ? 'bg-green-50 text-green-600' : 'bg-slate-100 text-slate-500'">{{ f.shared ? "公开" : "私有" }}</span>
          </div>
          <p class="text-sm text-slate-400">{{ formatSize(f.fileSize) }} · {{ formatDate(f.createdAt) }}</p>
        </div>
        <div class="flex items-center gap-2 shrink-0">
          <button @click="api.downloadFile(f.id, f.originalName)" class="text-sm bg-blue-50 text-blue-600 hover:bg-blue-100 px-3 py-1.5 rounded-lg transition-colors font-medium">下载</button>
          <button @click="remove(f.id)" class="text-sm bg-red-50 text-red-500 hover:bg-red-100 px-3 py-1.5 rounded-lg transition-colors font-medium">删除</button>
        </div>
      </div>

      <!-- Pagination -->
      <div v-if="filteredFiles.length > pageSize" class="flex items-center justify-between px-4 py-3 bg-slate-50 border-t border-slate-200 text-sm">
        <span class="text-slate-500">共 {{ filteredFiles.length }} 条，{{ page }}/{{ totalPages }} 页</span>
        <div class="flex gap-1">
          <button @click="page = Math.max(1, page - 1)" :disabled="page <= 1" class="px-3 py-1 rounded bg-white border border-slate-200 text-slate-600 hover:bg-slate-100 disabled:opacity-40 disabled:cursor-not-allowed text-xs">上一页</button>
          <button @click="page = Math.min(totalPages, page + 1)" :disabled="page >= totalPages" class="px-3 py-1 rounded bg-white border border-slate-200 text-slate-600 hover:bg-slate-100 disabled:opacity-40 disabled:cursor-not-allowed text-xs">下一页</button>
        </div>
      </div>
    </div>
  </div>
</template>