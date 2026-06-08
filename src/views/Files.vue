<script setup>
import { ref, onMounted } from "vue"
import { api } from "../api/index.js"

const files = ref([])
const uploading = ref(false)
const error = ref("")

onMounted(() => loadFiles())

async function loadFiles() {
  try {
    const res = await api.getFiles()
    files.value = res.data || []
  } catch (e) {
    error.value = e.message
  }
}

async function upload(e) {
  const file = e.target.files[0]
  if (!file) return
  uploading.value = true
  error.value = ""
  try {
    await api.uploadFile(file)
    await loadFiles()
  } catch (e) {
    error.value = e.message
  } finally {
    uploading.value = false
    e.target.value = ""
  }
}

async function remove(id) {
  if (!confirm("确认删除？")) return
  try {
    await api.deleteFile(id)
    await loadFiles()
  } catch (e) {
    error.value = e.message
  }
}

function formatSize(bytes) {
  if (!bytes) return "0 B"
  const units = ["B", "KB", "MB", "GB"]
  let i = 0
  let size = bytes
  while (size >= 1024 && i < units.length - 1) { size /= 1024; i++ }
  return size.toFixed(1) + " " + units[i]
}

function formatDate(dateStr) {
  return new Date(dateStr).toLocaleString("zh-CN")
}
</script>

<template>
  <div class="max-w-3xl mx-auto px-4 py-8">
    <h1 class="text-2xl font-bold text-gray-900 mb-6">📁 文件管理</h1>

    <!-- Upload -->
    <div class="bg-white rounded-lg shadow-sm border p-4 mb-6">
      <label class="flex items-center justify-center gap-2 border-2 border-dashed border-gray-300 rounded-lg p-6 cursor-pointer hover:border-blue-400 transition-colors">
        <input type="file" @change="upload" class="hidden" :disabled="uploading" />
        <span class="text-2xl">📤</span>
        <span class="text-gray-600">{{ uploading ? "上传中..." : "点击上传文件" }}</span>
      </label>
    </div>

    <p v-if="error" class="text-red-500 text-sm mb-4">{{ error }}</p>

    <!-- File List -->
    <div v-if="files.length === 0" class="text-center text-gray-400 py-12">
      暂无文件
    </div>

    <div v-else class="bg-white rounded-lg shadow-sm border divide-y">
      <div v-for="f in files" :key="f.id" class="flex items-center gap-3 px-4 py-3 hover:bg-gray-50">
        <span class="text-xl">📄</span>
        <div class="flex-1 min-w-0">
          <p class="text-sm font-medium text-gray-900 truncate">{{ f.originalName }}</p>
          <p class="text-xs text-gray-500">{{ formatSize(f.fileSize) }} · {{ formatDate(f.createdAt) }}</p>
        </div>
        <div class="flex gap-2 shrink-0">
          <button @click="api.downloadFile(f.id)"
            class="text-sm text-blue-600 hover:text-blue-800 px-3 py-1">下载</button>
          <button @click="remove(f.id)" class="text-sm text-red-500 hover:text-red-700 px-3 py-1">删除</button>
        </div>
      </div>
    </div>
  </div>
</template>
