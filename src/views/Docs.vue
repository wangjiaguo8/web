<script setup>
import { ref, onMounted } from "vue"
import { api } from "../api/index.js"

const docs = ref([])
const currentDoc = ref(null)
const uploading = ref(false)
const error = ref("")

onMounted(() => loadDocs())

async function loadDocs() {
  try {
    const res = await api.getDocs()
    docs.value = res.data || []
  } catch (e) {}
}

async function upload(e) {
  const file = e.target.files[0]
  if (!file) return
  uploading.value = true
  error.value = ""
  try {
    const title = file.name.replace(/\.[^.]+$/, "")
    await api.uploadDoc(file, title)
    await loadDocs()
  } catch (e) {
    error.value = e.message
  } finally {
    uploading.value = false
    e.target.value = ""
  }
}

async function view(doc) {
  try {
    const res = await api.getDoc(doc.id)
    currentDoc.value = res.data
  } catch (e) {
    error.value = e.message
  }
}

async function remove(id) {
  if (!confirm("确认删除？")) return
  try {
    await api.deleteDoc(id)
    if (currentDoc.value?.id === id) currentDoc.value = null
    await loadDocs()
  } catch (e) {
    error.value = e.message
  }
}

function closeViewer() {
  currentDoc.value = null
}
</script>

<template>
  <div class="max-w-4xl mx-auto px-4 py-8">
    <h1 class="text-2xl font-bold text-gray-900 mb-6">📄 文档解析</h1>

    <!-- Upload -->
    <div class="mb-6">
      <label class="flex items-center justify-center gap-2 border-2 border-dashed border-gray-300 rounded-lg p-4 cursor-pointer hover:border-blue-400 transition-colors">
        <input type="file" accept=".html,.htm" @change="upload" class="hidden" :disabled="uploading" />
        <span class="text-gray-600">{{ uploading ? "上传中..." : "上传 HTML 文档" }}</span>
      </label>
    </div>

    <p v-if="error" class="text-red-500 text-sm mb-4">{{ error }}</p>

    <!-- Doc List -->
    <div v-if="docs.length === 0 && !currentDoc" class="text-center text-gray-400 py-12">
      暂无文档
    </div>

    <div v-if="!currentDoc" class="bg-white rounded-lg shadow-sm border divide-y">
      <div v-for="d in docs" :key="d.id" class="flex items-center gap-3 px-4 py-3 hover:bg-gray-50">
        <span class="text-xl">📄</span>
        <div class="flex-1 min-w-0">
          <p class="text-sm font-medium text-gray-900 truncate">{{ d.title }}</p>
          <p class="text-xs text-gray-500">{{ new Date(d.createdAt).toLocaleString("zh-CN") }}</p>
        </div>
        <div class="flex gap-2 shrink-0">
          <button @click="view(d)" class="text-sm text-blue-600 hover:text-blue-800 px-3 py-1">查看</button>
          <button @click="remove(d.id)" class="text-sm text-red-500 hover:text-red-700 px-3 py-1">删除</button>
        </div>
      </div>
    </div>

    <!-- Viewer Modal -->
    <div v-if="currentDoc" class="fixed inset-0 z-50 bg-black/50 flex flex-col">
      <div class="bg-white px-4 py-3 flex items-center justify-between shadow">
        <h3 class="font-medium truncate mr-4">{{ currentDoc.title }}</h3>
        <button @click="closeViewer" class="text-gray-500 hover:text-gray-700 text-lg px-2">✕ 关闭</button>
      </div>
      <iframe :srcdoc="currentDoc.htmlContent" class="flex-1 w-full bg-white"></iframe>
    </div>
  </div>
</template>
