<script setup>
import { ref, onMounted, onUnmounted } from "vue"
import { api } from "../api/index.js"

const musicList = ref([])
const currentMusic = ref(null)
const audio = ref(null)
const playing = ref(false)
const currentTime = ref(0)
const duration = ref(0)
const uploading = ref(false)
const error = ref("")
const isLoggedIn = ref(!!localStorage.getItem("token"))

onMounted(() => {
  loadMusic()
  audio.value = new Audio()
  audio.value.addEventListener("timeupdate", () => { currentTime.value = audio.value.currentTime })
  audio.value.addEventListener("loadedmetadata", () => { duration.value = audio.value.duration })
  audio.value.addEventListener("ended", () => { playing.value = false })
})

onUnmounted(() => {
  if (audio.value) { audio.value.pause(); audio.value = null }
})

async function loadMusic() {
  try {
    const res = await api.getMusic()
    musicList.value = res.data || []
  } catch (e) {}
}

function play(music) {
  if (currentMusic.value?.id === music.id && playing.value) {
    audio.value.pause()
    playing.value = false
    return
  }
  currentMusic.value = music
  audio.value.src = api.getStreamUrl(music.id)
  audio.value.play()
  playing.value = true
}

function togglePlay() {
  if (playing.value) {
    audio.value.pause()
  } else if (currentMusic.value) {
    audio.value.play()
  }
  playing.value = !playing.value
}

function seek(e) {
  const rect = e.currentTarget.getBoundingClientRect()
  const pct = (e.clientX - rect.left) / rect.width
  audio.value.currentTime = pct * (duration.value || 0)
}

function formatTime(s) {
  if (!s || isNaN(s)) return "00:00"
  const m = Math.floor(s / 60)
  const sec = Math.floor(s % 60)
  return String(m).padStart(2, "0") + ":" + String(sec).padStart(2, "0")
}

async function upload(e) {
  const file = e.target.files[0]
  if (!file) return
  uploading.value = true
  error.value = ""
  try {
    const title = file.name.replace(/\.[^.]+$/, "")
    await api.uploadMusic(file, title, "")
    await loadMusic()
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
    await api.deleteMusic(id)
    if (currentMusic.value?.id === id) {
      audio.value.pause()
      currentMusic.value = null
      playing.value = false
    }
    await loadMusic()
  } catch (e) {
    error.value = e.message
  }
}
</script>

<template>
  <div class="max-w-3xl mx-auto px-4 py-8 pb-32 md:pb-8">
    <h1 class="text-2xl font-bold text-gray-900 mb-6">🎵 音乐播放器</h1>

    <!-- Upload -->
    <div v-if="isLoggedIn" class="mb-6">
      <label class="flex items-center justify-center gap-2 border-2 border-dashed border-gray-300 rounded-lg p-4 cursor-pointer hover:border-blue-400 transition-colors">
        <input type="file" accept="audio/*" @change="upload" class="hidden" :disabled="uploading" />
        <span class="text-gray-600">{{ uploading ? "上传中..." : "上传音乐 (mp3/wav/flac/ogg)" }}</span>
      </label>
    </div>

    <p v-if="error" class="text-red-500 text-sm mb-4">{{ error }}</p>

    <!-- Music List -->
    <div v-if="musicList.length === 0" class="text-center text-gray-400 py-12">
      暂无音乐，{{ isLoggedIn ? "点击上方上传" : "请登录后上传" }}
    </div>

    <div v-else class="bg-white rounded-lg shadow-sm border divide-y mb-24 md:mb-0">
      <div v-for="m in musicList" :key="m.id"
        class="flex items-center gap-3 px-4 py-3 hover:bg-gray-50 cursor-pointer"
        :class="{ 'bg-blue-50': currentMusic?.id === m.id }"
        @click="play(m)">
        <span class="text-xl">{{ currentMusic?.id === m.id && playing ? "⏸️" : "▶️" }}</span>
        <div class="flex-1 min-w-0">
          <p class="text-sm font-medium text-gray-900 truncate">{{ m.title }}</p>
          <p class="text-xs text-gray-500">{{ m.artist }}</p>
        </div>
        <button v-if="isLoggedIn" @click.stop="remove(m.id)" class="text-sm text-red-500 hover:text-red-700 px-2">删除</button>
      </div>
    </div>

    <!-- Player Bar -->
    <div v-if="currentMusic" class="fixed bottom-16 md:bottom-0 left-0 right-0 bg-white border-t shadow-lg p-3 z-40">
      <div class="max-w-3xl mx-auto">
        <div class="flex items-center gap-3 mb-2">
          <button @click="togglePlay" class="text-2xl w-10 h-10 flex items-center justify-center">
            {{ playing ? "⏸️" : "▶️" }}
          </button>
          <div class="flex-1 min-w-0">
            <p class="text-sm font-medium truncate">{{ currentMusic.title }}</p>
            <p class="text-xs text-gray-500">{{ currentMusic.artist }}</p>
          </div>
        </div>
        <div class="relative h-2 bg-gray-200 rounded-full cursor-pointer" @click="seek">
          <div class="absolute left-0 top-0 h-full bg-blue-500 rounded-full transition-all"
            :style="{ width: (duration ? (currentTime / duration) * 100 : 0) + '%' }"></div>
        </div>
        <div class="flex justify-between text-xs text-gray-400 mt-1">
          <span>{{ formatTime(currentTime) }}</span>
          <span>{{ formatTime(duration) }}</span>
        </div>
      </div>
    </div>
  </div>
</template>
