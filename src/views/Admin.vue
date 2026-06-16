<script setup>
import { ref, computed, onMounted } from "vue"
import { api } from "../api/index.js"

const users = ref([])
const allFiles = ref([])
const allMusic = ref([])
const allDocs = ref([])
const stats = ref({ users: 0, files: 0, music: 0, documents: 0 })
const activeTab = ref("dashboard")
const error = ref("")
const selectedFiles = ref(new Set())
const selectedMusic = ref(new Set())
const selectedDocs = ref(new Set())
const deleting = ref(false)

const pageSize = 15
const page = ref(1)

const pagedUsers = computed(() => {
  const list = filteredUsers.value
  const start = (page.value - 1) * pageSize
  return list.slice(start, start + pageSize)
})
const pagedFiles = computed(() => {
  const list = filteredFiles.value
  const start = (page.value - 1) * pageSize
  return list.slice(start, start + pageSize)
})
const pagedMusic = computed(() => {
  const list = filteredMusic.value
  const start = (page.value - 1) * pageSize
  return list.slice(start, start + pageSize)
})
const pagedDocs = computed(() => {
  const list = filteredDocs.value
  const start = (page.value - 1) * pageSize
  return list.slice(start, start + pageSize)
})
const totalUserPages = computed(() => Math.ceil(filteredUsers.value.length / pageSize) || 1)
const totalFilePages = computed(() => Math.ceil(filteredFiles.value.length / pageSize) || 1)
const totalMusicPages = computed(() => Math.ceil(filteredMusic.value.length / pageSize) || 1)
const totalDocPages = computed(() => Math.ceil(filteredDocs.value.length / pageSize) || 1)

function resetPage() { page.value = 1 }

const searchQuery = ref("")

onMounted(() => loadAll())

async function loadAll() {
  try {
    const [u, f, m, d, s] = await Promise.all([
      api.getUsers().catch(() => ({ data: [] })),
      api.adminFiles().catch(() => ({ data: [] })),
      api.adminMusic().catch(() => ({ data: [] })),
      api.adminDocuments().catch(() => ({ data: [] })),
      api.adminStats().catch(() => ({ data: { users: 0, files: 0, music: 0, documents: 0 } })),
    ])
    users.value = u.data || []
    allFiles.value = f.data || []
    allMusic.value = m.data || []
    allDocs.value = d.data || []
    stats.value = s.data || stats.value
    selectedFiles.value = new Set()
    selectedMusic.value = new Set()
    selectedDocs.value = new Set()
  } catch (e) { error.value = e.message }
}

const filteredUsers = computed(() => {
  const q = searchQuery.value.toLowerCase().trim()
  if (!q) return users.value
  return users.value.filter(u => u.username.toLowerCase().includes(q))
})
const filteredFiles = computed(() => {
  const q = searchQuery.value.toLowerCase().trim()
  if (!q) return allFiles.value
  return allFiles.value.filter(f =>
    f.originalName.toLowerCase().includes(q) ||
    (f.user?.username || "").toLowerCase().includes(q)
  )
})
const filteredMusic = computed(() => {
  const q = searchQuery.value.toLowerCase().trim()
  if (!q) return allMusic.value
  return allMusic.value.filter(m =>
    (m.title || "").toLowerCase().includes(q) ||
    (m.artist || "").toLowerCase().includes(q) ||
    (m.user?.username || "").toLowerCase().includes(q)
  )
})
const filteredDocs = computed(() => {
  const q = searchQuery.value.toLowerCase().trim()
  if (!q) return allDocs.value
  return allDocs.value.filter(d =>
    (d.title || "").toLowerCase().includes(q) ||
    (d.user?.username || "").toLowerCase().includes(q)
  )
})

async function deleteUser(id) {
  if (!confirm("确认删除该用户？")) return
  try {
    await api.deleteUser(id)
    await loadAll()
  } catch (e) { error.value = e.message }
}

function formatSize(bytes) {
  if (!bytes) return "0 B"
  const units = ["B", "KB", "MB", "GB"]
  let i = 0; let size = bytes
  while (size >= 1024 && i < units.length - 1) { size /= 1024; i++ }
  return size.toFixed(1) + " " + units[i]
}

function toggleSelect(set, id) {
  const s = new Set(set.value)
  if (s.has(id)) s.delete(id); else s.add(id)
  set.value = s
}
function toggleAll(set, list) {
  if (set.value.size === list.value.length) {
    set.value = new Set()
  } else {
    set.value = new Set(list.value.map(x => x.id))
  }
}
async function deleteSelected(type) {
  let set, label
  if (type === 'files') { set = selectedFiles; label = '文件' }
  else if (type === 'music') { set = selectedMusic; label = '音乐' }
  else { set = selectedDocs; label = '文档' }
  if (set.value.size === 0) return
  if (!confirm(`确认批量删除选中的 ${set.value.size} 个${label}？`)) return
  deleting.value = true
  try {
    const ids = Array.from(set.value)
    if (type === 'files') await api.adminDeleteFiles(ids)
    else if (type === 'music') await api.adminDeleteMusic(ids)
    else await api.adminDeleteDocuments(ids)
    await loadAll()
  } catch (e) { error.value = e.message }
  finally { deleting.value = false }
}
async function deleteOne(type, id) {
  if (!confirm("确认删除？")) return
  try {
    if (type === 'files') await api.adminDeleteFile(id)
    else if (type === 'music') await api.adminDeleteMusic(id)
    else await api.adminDeleteDocument(id)
    await loadAll()
  } catch (e) { error.value = e.message }
}
</script>

<template>
  <div class="max-w-5xl mx-auto px-4 py-6 md:py-10">
    <div class="mb-8">
      <h1 class="text-2xl md:text-3xl font-bold text-slate-800">管理后台</h1>
      <p class="text-slate-500 text-sm mt-1">系统管理和统计</p>
    </div>

    <!-- Tabs -->
    <div class="flex gap-1 mb-6 bg-slate-100 rounded-xl p-1 flex-wrap w-fit">
      <button v-for="tab in [{id:'dashboard',label:'概览',icon:'📊'},{id:'users',label:'用户',icon:'👥'},{id:'files',label:'文件',icon:'📁'},{id:'music',label:'音乐',icon:'🎵'},{id:'docs',label:'文档',icon:'📄'}]" :key="tab.id"
        @click="activeTab = tab.id; searchQuery = ''; resetPage()"
        class="px-4 py-2 rounded-lg text-sm font-medium transition-all"
        :class="activeTab === tab.id ? 'bg-white text-slate-800 shadow-sm' : 'text-slate-500 hover:text-slate-700'">
        {{ tab.icon }} {{ tab.label }}
      </button>
    </div>

    <p v-if="error" class="text-red-500 text-sm mb-4 bg-red-50 p-3 rounded-lg">{{ error }}</p>

    <!-- Dashboard Tab -->
    <div v-if="activeTab === 'dashboard'" class="grid grid-cols-2 md:grid-cols-4 gap-4 md:gap-6">
      <div class="bg-white rounded-2xl border border-slate-200 p-6 text-center hover:shadow-md transition-shadow">
        <div class="text-3xl mb-2">👥</div>
        <p class="text-2xl font-bold text-slate-800">{{ stats.users }}</p>
        <p class="text-sm text-slate-400">用户</p>
      </div>
      <div class="bg-white rounded-2xl border border-slate-200 p-6 text-center hover:shadow-md transition-shadow">
        <div class="text-3xl mb-2">📁</div>
        <p class="text-2xl font-bold text-slate-800">{{ stats.files }}</p>
        <p class="text-sm text-slate-400">文件</p>
      </div>
      <div class="bg-white rounded-2xl border border-slate-200 p-6 text-center hover:shadow-md transition-shadow">
        <div class="text-3xl mb-2">🎵</div>
        <p class="text-2xl font-bold text-slate-800">{{ stats.music }}</p>
        <p class="text-sm text-slate-400">音乐</p>
      </div>
      <div class="bg-white rounded-2xl border border-slate-200 p-6 text-center hover:shadow-md transition-shadow">
        <div class="text-3xl mb-2">📄</div>
        <p class="text-2xl font-bold text-slate-800">{{ stats.documents }}</p>
        <p class="text-sm text-slate-400">文档</p>
      </div>
    </div>

    <!-- Users Tab -->
    <div v-if="activeTab === 'users'" class="bg-white rounded-2xl border border-slate-200 overflow-hidden">
      <div class="px-6 py-4 bg-slate-50 border-b border-slate-200">
        <span class="font-medium text-slate-700">用户列表</span>
        <input v-model="searchQuery" @input="resetPage" placeholder="搜索用户名..." class="w-full border border-slate-300 rounded-lg px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-all mt-3" />
      </div>
      <div v-if="filteredUsers.length === 0" class="text-center text-slate-400 py-12">{{ users.length === 0 ? "暂无用户" : "未找到匹配的用户" }}</div>
      <template v-else>
        <div v-for="u in pagedUsers" :key="u.id" class="flex items-center gap-4 px-6 py-4 hover:bg-slate-50 border-b border-slate-100 last:border-b-0">
          <div class="w-10 h-10 rounded-xl bg-gradient-to-br from-blue-500 to-indigo-600 flex items-center justify-center text-sm font-bold text-white shrink-0">{{ u.username.charAt(0).toUpperCase() }}</div>
          <div class="flex-1 min-w-0">
            <p class="font-medium text-slate-800">{{ u.username }}</p>
            <p class="text-sm text-slate-400">
              <span class="px-2 py-0.5 rounded-full text-xs font-medium" :class="u.role === 'ROLE_ADMIN' ? 'bg-amber-50 text-amber-600' : 'bg-slate-100 text-slate-600'">{{ u.role === "ROLE_ADMIN" ? "管理员" : "用户" }}</span>
              <span class="ml-2">{{ new Date(u.createdAt).toLocaleString("zh-CN") }}</span>
            </p>
          </div>
          <button v-if="u.role !== 'ROLE_ADMIN'" @click="deleteUser(u.id)" class="text-sm bg-red-50 text-red-500 hover:bg-red-100 px-3 py-1.5 rounded-lg transition-colors font-medium shrink-0">删除</button>
        </div>
        <!-- User Pagination -->
        <div v-if="filteredUsers.length > pageSize" class="flex items-center justify-between px-6 py-3 bg-slate-50 text-sm">
          <span class="text-slate-500">共 {{ filteredUsers.length }} 条，{{ page }}/{{ totalUserPages }} 页</span>
          <div class="flex gap-1">
            <button @click="page = Math.max(1, page - 1)" :disabled="page <= 1" class="px-3 py-1 rounded bg-white border border-slate-200 text-slate-600 hover:bg-slate-100 disabled:opacity-40 disabled:cursor-not-allowed text-xs">上一页</button>
            <button @click="page = Math.min(totalUserPages, page + 1)" :disabled="page >= totalUserPages" class="px-3 py-1 rounded bg-white border border-slate-200 text-slate-600 hover:bg-slate-100 disabled:opacity-40 disabled:cursor-not-allowed text-xs">下一页</button>
          </div>
        </div>
      </template>
    </div>

    <!-- Files Tab -->
    <div v-if="activeTab === 'files'" class="bg-white rounded-2xl border border-slate-200 overflow-hidden">
      <div class="px-6 py-4 bg-slate-50 border-b border-slate-200">
        <div class="flex items-center justify-between mb-3">
          <span class="font-medium text-slate-700">全部文件 ({{ filteredFiles.length }})</span>
          <div v-if="selectedFiles.size > 0" class="flex items-center gap-2">
            <span class="text-xs text-blue-600 font-medium">已选 {{ selectedFiles.size }}</span>
            <button @click="selectedFiles = new Set()" class="text-xs text-slate-600 hover:text-slate-800 bg-white px-2 py-1 rounded border border-slate-200">取消</button>
            <button @click="deleteSelected('files')" :disabled="deleting" class="text-xs bg-red-500 text-white px-2 py-1 rounded hover:bg-red-600 disabled:opacity-50">批量删除</button>
          </div>
        </div>
        <input v-model="searchQuery" @input="resetPage" placeholder="搜索文件名或上传者..." class="w-full border border-slate-300 rounded-lg px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-all" />
      </div>
      <div v-if="filteredFiles.length === 0" class="text-center text-slate-400 py-12">{{ allFiles.length === 0 ? "暂无文件" : "未找到匹配的文件" }}</div>
      <template v-else>
        <div class="flex items-center gap-2 px-6 py-2 bg-slate-50/50 text-xs text-slate-400 border-b border-slate-100">
          <input type="checkbox" :checked="allFiles.length > 0 && selectedFiles.size === allFiles.length" @change="toggleAll(selectedFiles, allFiles)" class="accent-blue-600" />
          <span>全选</span>
        </div>
        <div v-for="f in pagedFiles" :key="f.id" class="flex items-center gap-3 px-6 py-3 hover:bg-slate-50 text-sm group border-b border-slate-100 last:border-b-0" :class="{'bg-blue-50/30': selectedFiles.has(f.id)}">
          <input type="checkbox" :checked="selectedFiles.has(f.id)" @change="toggleSelect(selectedFiles, f.id)" class="accent-blue-600 shrink-0" />
          <span class="shrink-0">📄</span>
          <div class="flex-1 min-w-0 truncate font-medium text-slate-700">{{ f.originalName }}</div>
          <span class="text-slate-400 shrink-0 text-xs">{{ formatSize(f.fileSize) }}</span>
          <span class="text-slate-400 shrink-0 text-xs">{{ f.user?.username || "未知" }}</span>
          <button @click="deleteOne('files', f.id)" class="text-xs text-red-400 hover:text-red-600 opacity-0 group-hover:opacity-100 transition-opacity shrink-0">删除</button>
        </div>
        <!-- File Pagination -->
        <div v-if="filteredFiles.length > pageSize" class="flex items-center justify-between px-6 py-3 bg-slate-50 text-sm">
          <span class="text-slate-500">共 {{ filteredFiles.length }} 条，{{ page }}/{{ totalFilePages }} 页</span>
          <div class="flex gap-1">
            <button @click="page = Math.max(1, page - 1)" :disabled="page <= 1" class="px-3 py-1 rounded bg-white border border-slate-200 text-slate-600 hover:bg-slate-100 disabled:opacity-40 disabled:cursor-not-allowed text-xs">上一页</button>
            <button @click="page = Math.min(totalFilePages, page + 1)" :disabled="page >= totalFilePages" class="px-3 py-1 rounded bg-white border border-slate-200 text-slate-600 hover:bg-slate-100 disabled:opacity-40 disabled:cursor-not-allowed text-xs">下一页</button>
          </div>
        </div>
      </template>
    </div>

    <!-- Music Tab -->
    <div v-if="activeTab === 'music'" class="bg-white rounded-2xl border border-slate-200 overflow-hidden">
      <div class="px-6 py-4 bg-slate-50 border-b border-slate-200">
        <div class="flex items-center justify-between mb-3">
          <span class="font-medium text-slate-700">全部音乐 ({{ filteredMusic.length }})</span>
          <div v-if="selectedMusic.size > 0" class="flex items-center gap-2">
            <span class="text-xs text-blue-600 font-medium">已选 {{ selectedMusic.size }}</span>
            <button @click="selectedMusic = new Set()" class="text-xs text-slate-600 hover:text-slate-800 bg-white px-2 py-1 rounded border border-slate-200">取消</button>
            <button @click="deleteSelected('music')" :disabled="deleting" class="text-xs bg-red-500 text-white px-2 py-1 rounded hover:bg-red-600 disabled:opacity-50">批量删除</button>
          </div>
        </div>
        <input v-model="searchQuery" @input="resetPage" placeholder="搜索歌曲名、歌手或上传者..." class="w-full border border-slate-300 rounded-lg px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-all" />
      </div>
      <div v-if="filteredMusic.length === 0" class="text-center text-slate-400 py-12">{{ allMusic.length === 0 ? "暂无音乐" : "未找到匹配的音乐" }}</div>
      <template v-else>
        <div class="flex items-center gap-2 px-6 py-2 bg-slate-50/50 text-xs text-slate-400 border-b border-slate-100">
          <input type="checkbox" :checked="allMusic.length > 0 && selectedMusic.size === allMusic.length" @change="toggleAll(selectedMusic, allMusic)" class="accent-blue-600" />
          <span>全选</span>
        </div>
        <div v-for="m in pagedMusic" :key="m.id" class="flex items-center gap-3 px-6 py-3 hover:bg-slate-50 text-sm group border-b border-slate-100 last:border-b-0" :class="{'bg-blue-50/30': selectedMusic.has(m.id)}">
          <input type="checkbox" :checked="selectedMusic.has(m.id)" @change="toggleSelect(selectedMusic, m.id)" class="accent-blue-600 shrink-0" />
          <span class="shrink-0">🎵</span>
          <div class="flex-1 min-w-0 truncate font-medium text-slate-700">{{ m.title }}</div>
          <span class="text-slate-400 shrink-0 text-xs">{{ m.artist || "未知" }}</span>
          <span class="text-slate-400 shrink-0 text-xs">{{ m.user?.username || "未知" }}</span>
          <button @click="deleteOne('music', m.id)" class="text-xs text-red-400 hover:text-red-600 opacity-0 group-hover:opacity-100 transition-opacity shrink-0">删除</button>
        </div>
        <!-- Music Pagination -->
        <div v-if="filteredMusic.length > pageSize" class="flex items-center justify-between px-6 py-3 bg-slate-50 text-sm">
          <span class="text-slate-500">共 {{ filteredMusic.length }} 条，{{ page }}/{{ totalMusicPages }} 页</span>
          <div class="flex gap-1">
            <button @click="page = Math.max(1, page - 1)" :disabled="page <= 1" class="px-3 py-1 rounded bg-white border border-slate-200 text-slate-600 hover:bg-slate-100 disabled:opacity-40 disabled:cursor-not-allowed text-xs">上一页</button>
            <button @click="page = Math.min(totalMusicPages, page + 1)" :disabled="page >= totalMusicPages" class="px-3 py-1 rounded bg-white border border-slate-200 text-slate-600 hover:bg-slate-100 disabled:opacity-40 disabled:cursor-not-allowed text-xs">下一页</button>
          </div>
        </div>
      </template>
    </div>

    <!-- Docs Tab -->
    <div v-if="activeTab === 'docs'" class="bg-white rounded-2xl border border-slate-200 overflow-hidden">
      <div class="px-6 py-4 bg-slate-50 border-b border-slate-200">
        <div class="flex items-center justify-between mb-3">
          <span class="font-medium text-slate-700">全部文档 ({{ filteredDocs.length }})</span>
          <div v-if="selectedDocs.size > 0" class="flex items-center gap-2">
            <span class="text-xs text-blue-600 font-medium">已选 {{ selectedDocs.size }}</span>
            <button @click="selectedDocs = new Set()" class="text-xs text-slate-600 hover:text-slate-800 bg-white px-2 py-1 rounded border border-slate-200">取消</button>
            <button @click="deleteSelected('docs')" :disabled="deleting" class="text-xs bg-red-500 text-white px-2 py-1 rounded hover:bg-red-600 disabled:opacity-50">批量删除</button>
          </div>
        </div>
        <input v-model="searchQuery" @input="resetPage" placeholder="搜索文档名或上传者..." class="w-full border border-slate-300 rounded-lg px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-all" />
      </div>
      <div v-if="filteredDocs.length === 0" class="text-center text-slate-400 py-12">{{ allDocs.length === 0 ? "暂无文档" : "未找到匹配的文档" }}</div>
      <template v-else>
        <div class="flex items-center gap-2 px-6 py-2 bg-slate-50/50 text-xs text-slate-400 border-b border-slate-100">
          <input type="checkbox" :checked="allDocs.length > 0 && selectedDocs.size === allDocs.length" @change="toggleAll(selectedDocs, allDocs)" class="accent-blue-600" />
          <span>全选</span>
        </div>
        <div v-for="d in pagedDocs" :key="d.id" class="flex items-center gap-3 px-6 py-3 hover:bg-slate-50 text-sm group border-b border-slate-100 last:border-b-0" :class="{'bg-blue-50/30': selectedDocs.has(d.id)}">
          <input type="checkbox" :checked="selectedDocs.has(d.id)" @change="toggleSelect(selectedDocs, d.id)" class="accent-blue-600 shrink-0" />
          <span class="shrink-0">📄</span>
          <div class="flex-1 min-w-0 truncate font-medium text-slate-700">{{ d.title }}</div>
          <span class="text-slate-400 shrink-0 text-xs">{{ d.user?.username || "未知" }}</span>
          <button @click="deleteOne('docs', d.id)" class="text-xs text-red-400 hover:text-red-600 opacity-0 group-hover:opacity-100 transition-opacity shrink-0">删除</button>
        </div>
        <!-- Doc Pagination -->
        <div v-if="filteredDocs.length > pageSize" class="flex items-center justify-between px-6 py-3 bg-slate-50 text-sm">
          <span class="text-slate-500">共 {{ filteredDocs.length }} 条，{{ page }}/{{ totalDocPages }} 页</span>
          <div class="flex gap-1">
            <button @click="page = Math.max(1, page - 1)" :disabled="page <= 1" class="px-3 py-1 rounded bg-white border border-slate-200 text-slate-600 hover:bg-slate-100 disabled:opacity-40 disabled:cursor-not-allowed text-xs">上一页</button>
            <button @click="page = Math.min(totalDocPages, page + 1)" :disabled="page >= totalDocPages" class="px-3 py-1 rounded bg-white border border-slate-200 text-slate-600 hover:bg-slate-100 disabled:opacity-40 disabled:cursor-not-allowed text-xs">下一页</button>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>