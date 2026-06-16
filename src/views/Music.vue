<script setup>
import { ref, computed, onMounted, onUnmounted } from "vue"
import { api } from "../api/index.js"

const musicList = ref([])
const currentMusic = ref(null)
const playing = ref(false)
const currentTime = ref(0)
const duration = ref(0)
const selected = ref(new Set())
const uploading = ref(false)
const error = ref("")
const playError = ref("")
const isLoggedIn = ref(!!localStorage.getItem("token"))
const searchQuery = ref("")
const page = ref(1)
const pageSize = 10

let audioEl = null

onMounted(() => {
  loadMusic()
  audioEl = new Audio()
  audioEl.addEventListener("timeupdate", () => { currentTime.value = audioEl.currentTime })
  audioEl.addEventListener("loadedmetadata", () => { duration.value = audioEl.duration })
  audioEl.addEventListener("ended", () => { playing.value = false; currentTime.value = 0 })
  audioEl.addEventListener("error", () => { playError.value = "播放失败，文件可能已损坏或格式不支持"; playing.value = false })
  audioEl.addEventListener("canplay", () => { playError.value = "" })
})
onUnmounted(() => { if (audioEl) { audioEl.pause(); audioEl = null } })

const filteredMusic = computed(() => {
  const q = searchQuery.value.toLowerCase().trim()
  if (!q) return musicList.value
  return musicList.value.filter(m =>
    (m.title || "").toLowerCase().includes(q) || (m.artist || "").toLowerCase().includes(q)
  )
})
const pagedMusic = computed(() => {
  const list = filteredMusic.value; const start = (page.value - 1) * pageSize
  return list.slice(start, start + pageSize)
})
const totalPages = computed(() => Math.ceil(filteredMusic.value.length / pageSize) || 1)
function resetPage() { page.value = 1 }

async function loadMusic() {
  try { const res = await api.getMusic(); musicList.value = res.data || [] } catch {}
}

function play(music) {
  playError.value = ""
  if (currentMusic.value?.id === music.id && playing.value) { audioEl.pause(); playing.value = false; return }
  currentMusic.value = music
  audioEl.src = api.getStreamUrl(music.id)
  audioEl.play().then(() => { playing.value = true }).catch(e => { playError.value = "播放失败: " + e.message })
}
function togglePlay() {
  if (!currentMusic.value) return; playError.value = ""
  if (playing.value) { audioEl.pause(); playing.value = false }
  else { audioEl.play().then(() => { playing.value = true }).catch(e => { playError.value = "播放失败: " + e.message }) }
}
function seek(e) {
  const rect = e.currentTarget.getBoundingClientRect()
  const pct = Math.max(0, Math.min(1, (e.clientX - rect.left) / rect.width))
  if (audioEl && duration.value) audioEl.currentTime = pct * duration.value
}
function formatTime(s) {
  if (!s || isNaN(s)) return "00:00"
  const m = Math.floor(s / 60); const sec = Math.floor(s % 60)
  return String(m).padStart(2, "0") + ":" + String(sec).padStart(2, "0")
}
const progressPct = computed(() => { if (!duration.value) return 0; return (currentTime.value / duration.value) * 100 })

async function upload(e) {
  const file = e.target.files[0]; if (!file) return
  // 同名检查
  const title = file.name.replace(/\.[^.]+$/, "")
  const dup = musicList.value.find(m => m.title === title)
  if (dup) { error.value = "同名音乐已存在，请重命名后上传"; e.target.value = ""; return }
  uploading.value = true; error.value = ""
  try { await api.uploadMusic(file, title, ""); await loadMusic() }
  catch (e) { error.value = e.message }
  finally { uploading.value = false; e.target.value = "" }
}

function toggleSelect(id) {
  const s = new Set(selected.value); if (s.has(id)) s.delete(id); else s.add(id); selected.value = s
}
function toggleAll() {
  if (selected.value.size === musicList.value.length) selected.value = new Set()
  else selected.value = new Set(musicList.value.map(m => m.id))
}
async function removeSelected() {
  if (selected.value.size === 0) return
  if (!confirm("确认删除选中的 " + selected.value.size + " 首音乐？")) return
  try {
    await api.deleteMusicBatch(Array.from(selected.value)); selected.value.clear()
    if (currentMusic.value && selected.value.has(currentMusic.value.id)) { audioEl.pause(); currentMusic.value = null; playing.value = false }
    await loadMusic()
  } catch (e) { error.value = e.message }
}
async function remove(id) {
  if (!confirm("确认删除？")) return
  try {
    await api.deleteMusic(id)
    if (currentMusic.value?.id === id) { audioEl.pause(); currentMusic.value = null; playing.value = false; currentTime.value = 0; duration.value = 0 }
    await loadMusic()
  } catch (e) { error.value = e.message }
}
</script>

<template>
  <div class="max-w-3xl mx-auto px-4 py-6 md:py-10 pb-36 md:pb-10">
    <div class="flex items-center justify-between mb-8">
      <div>
        <h1 class="text-2xl md:text-3xl font-bold text-slate-800">音乐播放器</h1>
        <p class="text-slate-500 text-sm mt-1">上传并在线播放你的音乐</p>
      </div>
      <div v-if="isLoggedIn" class="relative">
        <input type="file" accept="audio/*" @change="upload" :disabled="uploading" class="absolute inset-0 opacity-0 cursor-pointer" />
        <div class="bg-blue-600 text-white px-4 py-2 rounded-lg text-sm font-medium hover:bg-blue-700 transition-colors shadow-sm cursor-pointer">{{ uploading ? "上传中..." : "+ 上传音乐" }}</div>
      </div>
    </div>

    <div class="relative mb-4">
      <input v-model="searchQuery" @input="resetPage" placeholder="搜索歌曲名或歌手..." class="w-full border border-slate-300 rounded-xl px-4 py-3 pl-10 text-sm outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-all bg-white" />
      <span class="absolute left-3.5 top-1/2 -translate-y-1/2 text-slate-400 text-base">🔍</span>
    </div>

    <p v-if="error" class="text-red-500 text-sm mb-4 bg-red-50 p-3 rounded-lg">{{ error }}</p>

    <div v-if="musicList.length === 0 && !searchQuery" class="text-center py-16 bg-white/60 rounded-2xl border border-dashed border-slate-300">
      <div class="text-5xl mb-4">🎵</div>
      <p class="text-slate-500">{{ isLoggedIn ? "点击右上角上传你的第一首音乐" : "请登录后上传音乐" }}</p>
    </div>
    <div v-else-if="filteredMusic.length === 0" class="text-center py-12 bg-white/60 rounded-2xl border border-dashed border-slate-300">
      <div class="text-4xl mb-3">🔍</div><p class="text-slate-400">未找到匹配的音乐</p>
    </div>

    <div v-else class="space-y-2">
      <div class="flex items-center gap-3 px-4 py-2 bg-white rounded-xl border border-slate-200">
        <input type="checkbox" :checked="musicList.length > 0 && selected.size === musicList.length" @change="toggleAll" class="w-4 h-4 text-blue-600 rounded accent-blue-600" />
        <span class="text-xs text-slate-500 font-medium">全选 ({{ filteredMusic.length }} 项)</span>
      </div>
      <div v-for="m in pagedMusic" :key="m.id"
        class="flex items-center gap-3 px-4 py-3 bg-white rounded-xl border border-slate-200/60 hover:border-blue-200 hover:shadow-sm transition-all duration-200 group"
        :class="{ 'border-blue-300 bg-blue-50/50 shadow-sm': currentMusic?.id === m.id, 'bg-blue-50/50': selected.has(m.id) }">
        <input type="checkbox" :checked="selected.has(m.id)" @click.stop @change="toggleSelect(m.id)" class="w-4 h-4 text-blue-600 rounded shrink-0 accent-blue-600" />
        <div @click="play(m)" class="flex items-center gap-3 flex-1 min-w-0 cursor-pointer">
          <div class="w-10 h-10 rounded-full flex items-center justify-center text-lg shrink-0"
            :class="currentMusic?.id === m.id && playing ? 'bg-blue-100 text-blue-600' : 'bg-slate-100 text-slate-500 group-hover:bg-blue-50 group-hover:text-blue-500'">
            {{ currentMusic?.id === m.id && playing ? "⏸️" : "▶️" }}
          </div>
          <div class="flex-1 min-w-0"><p class="font-medium text-slate-800 truncate">{{ m.title }}</p><p class="text-sm text-slate-400">{{ m.artist }}</p></div>
        </div>
        <div class="text-xs text-slate-400 shrink-0">{{ m.fileSize ? (m.fileSize / 1024 / 1024).toFixed(1) + " MB" : "" }}</div>
        <button v-if="isLoggedIn" @click.stop="remove(m.id)" class="text-red-400 hover:text-red-600 opacity-0 group-hover:opacity-100 transition-all px-2 py-1 text-sm shrink-0">删除</button>
      </div>

      <!-- Pagination -->
      <div v-if="filteredMusic.length > pageSize" class="flex items-center justify-between px-4 py-3 bg-white rounded-xl border border-slate-200 text-sm">
        <span class="text-slate-500">共 {{ filteredMusic.length }} 条，{{ page }}/{{ totalPages }} 页</span>
        <div class="flex gap-1">
          <button @click="page = Math.max(1, page - 1)" :disabled="page <= 1" class="px-3 py-1 rounded bg-white border border-slate-200 text-slate-600 hover:bg-slate-100 disabled:opacity-40 disabled:cursor-not-allowed text-xs">上一页</button>
          <button @click="page = Math.min(totalPages, page + 1)" :disabled="page >= totalPages" class="px-3 py-1 rounded bg-white border border-slate-200 text-slate-600 hover:bg-slate-100 disabled:opacity-40 disabled:cursor-not-allowed text-xs">下一页</button>
        </div>
      </div>
    </div>

    <p v-if="playError" class="text-red-500 text-sm mt-4 bg-red-50 p-3 rounded-lg">{{ playError }}</p>

    <div v-if="currentMusic" class="fixed bottom-16 md:bottom-0 left-0 right-0 bg-white/95 backdrop-blur-md border-t border-slate-200 shadow-lg z-40 safe-area-bottom">
      <div class="max-w-3xl mx-auto px-4 py-3">
        <div class="relative h-1.5 bg-slate-200 rounded-full cursor-pointer mb-3 group/progress" @click="seek">
          <div class="absolute left-0 top-0 h-full bg-gradient-to-r from-blue-500 to-indigo-500 rounded-full transition-all duration-100" :style="{ width: progressPct + '%' }"></div>
          <div class="absolute top-1/2 -translate-y-1/2 w-3 h-3 bg-white border-2 border-blue-500 rounded-full shadow opacity-0 group-hover/progress:opacity-100" :style="{ left: 'calc(' + progressPct + '% - 6px)' }"></div>
        </div>
        <div class="flex items-center gap-4">
          <button @click="togglePlay" class="w-10 h-10 rounded-full bg-gradient-to-br from-blue-500 to-indigo-600 text-white flex items-center justify-center shadow-md hover:shadow-lg transition-shadow shrink-0"><span class="text-lg">{{ playing ? "⏸" : "▶" }}</span></button>
          <div class="flex-1 min-w-0"><p class="text-sm font-medium text-slate-800 truncate">{{ currentMusic.title }}</p><p class="text-xs text-slate-400">{{ currentMusic.artist }}</p></div>
          <div class="text-xs text-slate-400 font-mono shrink-0">{{ formatTime(currentTime) }} / {{ formatTime(duration) }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.safe-area-bottom { padding-bottom: env(safe-area-inset-bottom, 0px); }
</style>