<script setup>
import { ref } from "vue"
import { useRouter } from "vue-router"
import { api } from "../api/index.js"

const router = useRouter()
const isLogin = ref(true)
const username = ref("")
const password = ref("")
const error = ref("")
const loading = ref(false)

async function submit() {
  error.value = ""
  loading.value = true
  try {
    const fn = isLogin.value ? api.login : api.register
    const res = await fn(username.value, password.value)
    const d = res.data
    localStorage.setItem("token", d.token)
    localStorage.setItem("username", d.username)
    localStorage.setItem("role", d.role)
    localStorage.setItem("userId", d.userId)
    router.push("/")
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="max-w-sm mx-auto px-4 py-16">
    <h1 class="text-2xl font-bold text-gray-900 text-center mb-8">
      {{ isLogin ? "登录" : "注册" }}
    </h1>

    <form @submit.prevent="submit" class="space-y-4">
      <div>
        <label class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
        <input v-model="username" type="text" required minlength="2"
          class="w-full border rounded-lg px-4 py-3 text-base focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none" />
      </div>
      <div>
        <label class="block text-sm font-medium text-gray-700 mb-1">密码</label>
        <input v-model="password" type="password" required minlength="4"
          class="w-full border rounded-lg px-4 py-3 text-base focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none" />
      </div>

      <p v-if="error" class="text-red-500 text-sm">{{ error }}</p>

      <button type="submit" :disabled="loading"
        class="w-full bg-blue-600 text-white rounded-lg px-4 py-3 text-base font-medium hover:bg-blue-700 disabled:opacity-50 transition-colors">
        {{ loading ? "处理中..." : isLogin ? "登录" : "注册" }}
      </button>
    </form>

    <p class="text-center text-sm text-gray-500 mt-6">
      {{ isLogin ? "还没有账号？" : "已有账号？" }}
      <button @click="isLogin = !isLogin" class="text-blue-600 hover:underline">
        {{ isLogin ? "去注册" : "去登录" }}
      </button>
    </p>

    <div class="mt-6 p-4 bg-gray-50 rounded-lg border text-sm text-gray-500">
      <p class="font-medium mb-1">演示账号：</p>
      <p>管理员：admin / admin123</p>
      <p>普通用户：注册即可</p>
      <p>游客：无需登录可浏览首页和音乐</p>
    </div>
  </div>
</template>
