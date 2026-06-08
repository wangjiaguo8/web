<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { api } from './api/index.js'

const router = useRouter()
const route = useRoute()
const isLoggedIn = ref(!!localStorage.getItem('token'))
const isAdmin = ref(localStorage.getItem('role') === 'ROLE_ADMIN')

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  localStorage.removeItem('role')
  isLoggedIn.value = false
  isAdmin.value = false
  router.push('/')
}

const navLinks = computed(() => {
  const links = [
    { path: '/', label: '首页', icon: '🏠' },
    { path: '/music', label: '音乐', icon: '🎵' },
  ]
  if (isLoggedIn.value) {
    links.push({ path: '/files', label: '文件', icon: '📁' })
    links.push({ path: '/docs', label: '文档', icon: '📄' })
  }
  if (isAdmin.value) {
    links.push({ path: '/admin', label: '管理', icon: '⚙️' })
  }
  return links
})

const username = computed(() => localStorage.getItem('username') || '')
</script>

<template>
  <div class="min-h-screen flex flex-col bg-gray-50">
    <!-- PC Navbar -->
    <nav class="hidden md:flex bg-white shadow-sm border-b items-center px-6 py-3">
      <router-link to="/" class="text-lg font-bold text-gray-800 mr-8">MySite</router-link>
      <div class="flex gap-4 flex-1">
        <router-link v-for="link in navLinks" :key="link.path" :to="link.path"
          class="text-sm transition-colors px-2 py-1 rounded"
          :class="route.path === link.path ? 'text-blue-600 bg-blue-50' : 'text-gray-600 hover:text-blue-600'">
          {{ link.icon }} {{ link.label }}
        </router-link>
      </div>
      <div class="flex items-center gap-3">
        <template v-if="isLoggedIn">
          <span class="text-sm text-gray-500">{{ username }}</span>
          <button @click="logout" class="text-sm text-red-500 hover:text-red-700">退出</button>
        </template>
        <router-link v-else to="/login" class="text-sm text-blue-600 hover:text-blue-800">登录</router-link>
      </div>
    </nav>

    <!-- Main Content -->
    <main class="flex-1 pb-20 md:pb-0">
      <router-view />
    </main>

    <!-- Mobile Bottom Nav -->
    <nav class="fixed bottom-0 left-0 right-0 md:hidden bg-white border-t flex justify-around py-2 z-50">
      <router-link v-for="link in navLinks" :key="link.path" :to="link.path"
        class="flex flex-col items-center px-3 py-1 text-xs"
        :class="route.path === link.path ? 'text-blue-600' : 'text-gray-500'">
        <span class="text-lg">{{ link.icon }}</span>
        <span>{{ link.label }}</span>
      </router-link>
      <template v-if="isLoggedIn">
        <button @click="logout" class="flex flex-col items-center px-3 py-1 text-xs text-red-500">
          <span class="text-lg">🚪</span>
          <span>退出</span>
        </button>
      </template>
      <router-link v-else to="/login" class="flex flex-col items-center px-3 py-1 text-xs text-gray-500">
        <span class="text-lg">🔑</span>
        <span>登录</span>
      </router-link>
    </nav>
  </div>
</template>
