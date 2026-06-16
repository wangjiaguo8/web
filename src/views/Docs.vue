<script setup>
import { ref, computed, onMounted } from "vue"
import { api } from "../api/index.js"

const docs = ref([])
const currentDoc = ref(null)
const uploading = ref(false)
const error = ref("")
const searchQuery = ref("")
const page = ref(1)
const pageSize = 10

onMounted(() => loadDocs())

const filteredDocs = computed(() => {
  const q = searchQuery.value.toLowerCase().trim()
  if (!q) return docs.value
  return docs.value.filter(d => (d.title || "").toLowerCase().includes(q))
})
const pagedDocs = computed(() => {
  const list = filteredDocs.value; const start = (page.value - 1) * pageSize
  return list.slice(start, start + pageSize)
})
const totalPages = computed(() => Math.ceil(filteredDocs.value.length / pageSize) || 1)
function resetPage() { page.value = 1 }

async function loadDocs() {
  try { const res = await api.getDocs(); docs.value = res.data || [] } catch {}
}

async function upload(e) {
  const file = e.target.files[0]; if (!file) return
  // 同名检查
  const title = file.name.replace(/\.[^.]+$/, "")
  const dup = docs.value.find(d => d.title === title)
  if (dup) { error.value = "同名文档已存在，请重命名后上传"; e.target.value = ""; return }
  uploading.value = true; error.value = ""
  try { await api.uploadDoc(file, title); await loadDocs() }
  catch (e) { error.value = e.message }
  finally { uploading.value = false; e.target.value = "" }
}

async function view(doc) {
  try { const res = await api.getDoc(doc.id); currentDoc.value = res.data } catch (e) { error.value = e.message }
}
async function remove(id) {
  if (!confirm("确认删除？")) return
  try { await api.deleteDoc(id); if (currentDoc.value?.id === id) currentDoc.value = null; await loadDocs() }
  catch (e) { error.value = e.message }
}
function closeViewer() { currentDoc.value = null }
</script>

<template>
  <div class="max-w-4xl mx-auto px-4 py-6 md:py-10">
    <div class="flex items-center justify-between mb-8">
      <div><h1 class="text-2xl md:text-3xl font-bold text-slate-800">文档解析</h1><p class="text-slate-500 text-sm mt-1">上传 HTML 文档，在线查看</p></div>
    </div>

    <div class="relative mb-4">
      <input v-model="searchQuery" @input="resetPage" placeholder="搜索文档名..." class="w-full border border-slate-300 rounded-xl px-4 py-3 pl-10 text-sm outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-all bg-white" />
      <span class="absolute left-3.5 top-1/2 -translate-y-1/2 text-slate-400 text-base">🔍</span>
    </div>

    <div class="mb-6">
      <label class="flex flex-col items-center justify-center gap-2 border-2 border-dashed border-slate-300 rounded-2xl p-8 cursor-pointer hover:border-blue-400 hover:bg-blue-50/30 transition-all">
        <input type="file" accept=".html,.htm" @change="upload" class="hidden" :disabled="uploading" />
        <span class="text-3xl">📄</span>
        <span class="text-slate-600 font-medium">{{ uploading ? "上传中..." : "上传 HTML 文档" }}</span>
      </label>
    </div>

    <p v-if="error" class="text-red-500 text-sm mb-4 bg-red-50 p-3 rounded-lg">{{ error }}</p>

    <div v-if="docs.length === 0 && !currentDoc && !searchQuery" class="text-center py-16 bg-white/60 rounded-2xl border border-dashed border-slate-300">
      <div class="text-5xl mb-4">📄</div><p class="text-slate-500">暂无文档，点击上方上传</p>
    </div>

    <template v-if="!currentDoc">
      <div v-if="docs.length > 0 && filteredDocs.length === 0" class="text-center py-12 bg-white/60 rounded-2xl border border-dashed border-slate-300">
        <div class="text-4xl mb-3">🔍</div><p class="text-slate-400">未找到匹配的文档</p>
      </div>
      <div v-if="docs.length > 0 && filteredDocs.length > 0" class="space-y-2">
        <div v-for="d in pagedDocs" :key="d.id"
          class="flex items-center gap-3 md:gap-4 px-4 md:px-5 py-3 md:py-4 bg-white rounded-2xl border border-slate-200 hover:border-blue-200 hover:shadow-sm transition-all cursor-pointer group" @click="view(d)">
          <span class="text-2xl">📄</span>
          <div class="flex-1 min-w-0"><p class="font-medium text-slate-800 truncate">{{ d.title }}</p><p class="text-sm text-slate-400">{{ new Date(d.createdAt).toLocaleString("zh-CN") }}</p></div>
          <button @click.stop="remove(d.id)" class="text-sm text-red-400 hover:text-red-600 opacity-0 group-hover:opacity-100 transition-all px-3 py-1.5">删除</button>
        </div>

        <!-- Pagination -->
        <div v-if="filteredDocs.length > pageSize" class="flex items-center justify-between px-4 py-3 bg-white rounded-xl border border-slate-200 text-sm">
          <span class="text-slate-500">共 {{ filteredDocs.length }} 条，{{ page }}/{{ totalPages }} 页</span>
          <div class="flex gap-1">
            <button @click="page = Math.max(1, page - 1)" :disabled="page <= 1" class="px-3 py-1 rounded bg-white border border-slate-200 text-slate-600 hover:bg-slate-100 disabled:opacity-40 disabled:cursor-not-allowed text-xs">上一页</button>
            <button @click="page = Math.min(totalPages, page + 1)" :disabled="page >= totalPages" class="px-3 py-1 rounded bg-white border border-slate-200 text-slate-600 hover:bg-slate-100 disabled:opacity-40 disabled:cursor-not-allowed text-xs">下一页</button>
          </div>
        </div>
      </div>
    </template>

    <div v-if="currentDoc" class="fixed inset-0 z-50 bg-black/40 backdrop-blur-sm flex flex-col">
      <div class="bg-white px-5 py-4 flex items-center justify-between border-b border-slate-200">
        <h3 class="font-medium text-slate-800 truncate mr-4">{{ currentDoc.title }}</h3>
        <button @click="closeViewer" class="text-slate-400 hover:text-slate-600 bg-slate-100 hover:bg-slate-200 rounded-lg px-3 py-1.5 text-sm transition-colors">✕ 关闭</button>
      </div>
      <iframe :srcdoc="currentDoc.htmlContent" class="flex-1 w-full bg-white"></iframe>
    </div>
  </div>
</template>