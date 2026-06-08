<script setup>
import { ref, onMounted } from "vue"
import { api } from "../api/index.js"

const isLoggedIn = ref(!!localStorage.getItem("token"))
const username = ref(localStorage.getItem("username") || "")
const musicList = ref([])

onMounted(async () => {
  try {
    const res = await api.getMusic()
    musicList.value = res.data || []
  } catch (e) {}
})
</script>

<template>
  <div class="max-w-4xl mx-auto px-4 py-8 md:py-16">
    <!-- Hero -->
    <div class="text-center mb-12">
      <h1 class="text-3xl md:text-5xl font-bold text-gray-900 mb-4">
        {{ isLoggedIn ? "欢迎回来，" + username : "欢迎来到 MySite" }}
      </h1>
      <p class="text-base md:text-lg text-gray-600 max-w-xl mx-auto">
        个人云存储 · 音乐播放 · 文档解析 — 你的个人数字空间
      </p>
    </div>

    <!-- Feature Cards -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 md:gap-6 mb-12">
      <router-link to="/files" v-if="isLoggedIn"
        class="bg-white rounded-lg shadow-sm border p-5 md:p-6 hover:shadow-md transition-shadow">
        <div class="text-3xl mb-3">📁</div>
        <h3 class="font-semibold text-gray-900 mb-1">文件传输</h3>
        <p class="text-sm text-gray-500">上传、下载、管理文件，像微信文件传输助手一样方便</p>
      </router-link>

      <router-link to="/music"
        class="bg-white rounded-lg shadow-sm border p-5 md:p-6 hover:shadow-md transition-shadow">
        <div class="text-3xl mb-3">🎵</div>
        <h3 class="font-semibold text-gray-900 mb-1">音乐播放</h3>
        <p class="text-sm text-gray-500">在线播放云端音乐，支持 mp3/wav/flac 等格式</p>
      </router-link>

      <router-link to="/docs" v-if="isLoggedIn"
        class="bg-white rounded-lg shadow-sm border p-5 md:p-6 hover:shadow-md transition-shadow">
        <div class="text-3xl mb-3">📄</div>
        <h3 class="font-semibold text-gray-900 mb-1">文档解析</h3>
        <p class="text-sm text-gray-500">上传 HTML 文档，在线解析和展示</p>
      </router-link>
    </div>

    <!-- Recent Music -->
    <div v-if="musicList.length > 0" class="mb-8">
      <h2 class="text-lg font-semibold text-gray-900 mb-4">最近音乐</h2>
      <div class="bg-white rounded-lg shadow-sm border divide-y">
        <div v-for="m in musicList.slice(0, 5)" :key="m.id" class="flex items-center gap-3 px-4 py-3">
          <span class="text-xl">🎶</span>
          <div class="flex-1 min-w-0">
            <p class="text-sm font-medium text-gray-900 truncate">{{ m.title }}</p>
            <p class="text-xs text-gray-500">{{ m.artist }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
