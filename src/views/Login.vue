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
  <div class="min-h-[calc(100dvh-4rem)] md:min-h-[calc(100vh-4rem)] flex items-center justify-center px-4 py-8">
    <div class="w-full max-w-sm md:max-w-md">
      <div class="bg-white rounded-2xl shadow-xl border border-slate-200 px-5 py-6 md:p-8">
        <div class="text-center mb-6 md:mb-8">
          <img src="/logo.jpg" class="w-12 h-12 md:w-14 md:h-14 rounded-2xl mx-auto mb-3 md:mb-4 shadow-md object-cover border border-slate-200" />
          <h1 class="text-xl md:text-2xl font-bold text-slate-800">{{ isLogin ? "登录" : "注册" }}</h1>
          <p class="text-xs md:text-sm text-slate-500 mt-0.5 md:mt-1">{{ isLogin ? "欢迎回来" : "创建一个新账号" }}</p>
        </div>

        <form @submit.prevent="submit" class="space-y-4 md:space-y-5">
          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1">用户名</label>
            <input v-model="username" type="text" required minlength="2" placeholder="请输入用户名"
              class="w-full border border-slate-300 rounded-xl px-4 py-3 text-base focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none transition-all placeholder:text-slate-400" />
          </div>
          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1">密码</label>
            <input v-model="password" type="password" required minlength="4" placeholder="请输入密码"
              class="w-full border border-slate-300 rounded-xl px-4 py-3 text-base focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none transition-all placeholder:text-slate-400" />
          </div>

          <p v-if="error" class="text-red-500 text-sm bg-red-50 p-3 rounded-lg">{{ error }}</p>

          <button type="submit" :disabled="loading"
            class="w-full bg-gradient-to-r from-blue-600 to-indigo-600 text-white rounded-xl px-4 py-3 text-base font-medium hover:from-blue-700 hover:to-indigo-700 disabled:opacity-50 transition-all shadow-md min-h-[48px]">
            {{ loading ? "处理中..." : isLogin ? "登录" : "注册" }}
          </button>
        </form>

        <div class="text-center mt-5 md:mt-6">
          <span class="text-sm text-slate-500">
            {{ isLogin ? "还没有账号？" : "已有账号？" }}
          </span>
          <button @click="isLogin = !isLogin" class="text-sm text-blue-600 hover:text-blue-700 font-medium ml-1">
            {{ isLogin ? "去注册" : "去登录" }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>