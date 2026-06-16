<script setup>
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { api } from "./api/index.js"

const router = useRouter()
const route = useRoute()

const isLoggedIn = ref(!!localStorage.getItem("token"))
const isAdmin = ref(localStorage.getItem("role") === "ROLE_ADMIN")
const showChangePwd = ref(false)
const changePwdForm = ref({ oldPassword: "", newPassword: "", confirmPassword: "" })
const changePwdLoading = ref(false)
const changePwdError = ref("")
const changePwdSuccess = ref("")

watch(() => route.path, () => {
  isLoggedIn.value = !!localStorage.getItem("token")
  isAdmin.value = localStorage.getItem("role") === "ROLE_ADMIN"
})

function logout() {
  localStorage.removeItem("token")
  localStorage.removeItem("username")
  localStorage.removeItem("role")
  isLoggedIn.value = false
  isAdmin.value = false
  router.push("/")
}

function openChangePwd() {
  changePwdForm.value = { oldPassword: "", newPassword: "", confirmPassword: "" }
  changePwdError.value = ""
  changePwdSuccess.value = ""
  showChangePwd.value = true
}

async function submitChangePwd() {
  changePwdError.value = ""
  changePwdSuccess.value = ""
  if (changePwdForm.value.newPassword.length < 4) { changePwdError.value = "新密码至少 4 位"; return }
  if (changePwdForm.value.newPassword !== changePwdForm.value.confirmPassword) { changePwdError.value = "两次密码不一致"; return }
  changePwdLoading.value = true
  try {
    await api.changePassword(changePwdForm.value.oldPassword, changePwdForm.value.newPassword)
    changePwdSuccess.value = "密码修改成功"
    setTimeout(() => { showChangePwd.value = false }, 1500)
  } catch (e) { changePwdError.value = e.message }
  finally { changePwdLoading.value = false }
}

const username = computed(() => localStorage.getItem("username") || "")

const navLinks = computed(() => {
  const links = [
    { path: "/", label: "首页", icon: "🏠" },
    { path: "/music", label: "音乐", icon: "🎵" },
  ]
  if (isLoggedIn.value) {
    links.push({ path: "/chat", label: "AI", icon: "🤖" })
    links.push({ path: "/files", label: "文件", icon: "📁" })
    links.push({ path: "/docs", label: "文档", icon: "📄" })
  }
  if (isAdmin.value) {
    links.push({ path: "/admin", label: "管理", icon: "⚙️" })
  }
  return links
})
</script>

<template>
  <div class="min-h-dvh flex flex-col bg-gradient-to-br from-slate-50 to-blue-50">
    <header class="hidden md:block bg-white/80 backdrop-blur-md border-b border-slate-200/60 sticky top-0 z-50">
      <div class="max-w-6xl mx-auto px-6 h-16 flex items-center justify-between gap-4">
        <router-link to="/" class="flex items-center gap-2 shrink-0">
          <img src="/logo.jpg" class="w-8 h-8 rounded-lg object-cover shrink-0" />
          <span class="text-lg font-bold text-slate-800 hover:text-blue-600 transition-colors truncate">国子在线</span>
        </router-link>
        <nav class="flex items-center gap-0.5 overflow-x-auto scrollbar-none">
          <router-link v-for="link in navLinks" :key="link.path" :to="link.path"
            class="px-2.5 py-2 text-sm font-medium rounded-lg transition-all duration-200 whitespace-nowrap shrink-0"
            :class="route.path === link.path
              ? 'bg-blue-50 text-blue-700 shadow-sm'
              : 'text-slate-600 hover:text-slate-900 hover:bg-slate-100'">
            {{ link.icon }} {{ link.label }}
          </router-link>
        </nav>
        <div class="flex items-center gap-2 shrink-0">
          <template v-if="isLoggedIn">
            <span class="text-sm text-slate-500 bg-slate-100 px-3 py-1.5 rounded-full truncate max-w-[120px] cursor-pointer hover:bg-slate-200 transition-colors" @click="openChangePwd" title="点击修改密码">{{ username }}</span>
            <button @click="logout" class="text-sm text-red-500 hover:text-red-700 hover:bg-red-50 px-3 py-1.5 rounded-lg transition-colors whitespace-nowrap">退出</button>
          </template>
          <router-link v-else to="/login" class="text-sm bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition-colors shadow-sm whitespace-nowrap">登录</router-link>
        </div>
      </div>
    </header>

    <main class="flex-1 pb-16 md:pb-0">
      <router-view :key="$route.fullPath" />
    </main>

    <nav class="fixed bottom-0 left-0 right-0 md:hidden bg-white/95 backdrop-blur-md border-t border-slate-200 safe-area-bottom z-50 shadow-[0_-2px_10px_rgba(0,0,0,0.05)]">
      <div class="flex items-center justify-around py-1 max-w-lg mx-auto">
        <router-link v-for="link in navLinks" :key="link.path" :to="link.path"
          class="flex flex-col items-center justify-center px-2 py-1.5 text-xs rounded-lg transition-all mx-0.5 min-w-[52px] min-h-[48px]"
          :class="route.path === link.path ? 'text-blue-600 bg-blue-50' : 'text-slate-500 hover:text-slate-700'">
          <span class="text-xl leading-none mb-0.5">{{ link.icon }}</span>
          <span class="font-medium leading-tight">{{ link.label }}</span>
        </router-link>
        <template v-if="isLoggedIn">
          <button @click="openChangePwd" class="flex flex-col items-center justify-center px-2 py-1.5 text-xs text-slate-500 hover:text-blue-600 rounded-lg mx-0.5 min-w-[52px] min-h-[48px]">
            <span class="text-xl leading-none mb-0.5">🔑</span>
            <span class="font-medium leading-tight">密码</span>
          </button>
          <button @click="logout" class="flex flex-col items-center justify-center px-2 py-1.5 text-xs text-red-500 hover:bg-red-50 rounded-lg mx-0.5 min-w-[52px] min-h-[48px]">
            <span class="text-xl leading-none mb-0.5">🚪</span>
            <span class="font-medium leading-tight">退出</span>
          </button>
        </template>
        <router-link v-else to="/login" class="flex flex-col items-center justify-center px-2 py-1.5 text-xs text-blue-600 hover:bg-blue-50 rounded-lg mx-0.5 min-w-[52px] min-h-[48px]">
          <span class="text-xl leading-none mb-0.5">🔑</span>
          <span class="font-medium leading-tight">登录</span>
        </router-link>
      </div>
    </nav>

    <Teleport to="body">
      <div v-if="showChangePwd" class="fixed inset-0 z-[100] bg-black/40 backdrop-blur-sm flex items-center justify-center px-4" @click.self="showChangePwd = false">
        <div class="bg-white rounded-2xl shadow-xl border border-slate-200 p-6 w-full max-w-sm">
          <div class="flex items-center justify-between mb-5">
            <h3 class="text-lg font-bold text-slate-800">修改密码</h3>
            <button @click="showChangePwd = false" class="text-slate-400 hover:text-slate-600 text-xl leading-none">&times;</button>
          </div>
          <form @submit.prevent="submitChangePwd" class="space-y-4">
            <div>
              <label class="block text-sm font-medium text-slate-700 mb-1">原密码</label>
              <input v-model="changePwdForm.oldPassword" type="password" required placeholder="输入原密码" class="w-full border border-slate-300 rounded-lg px-3 py-2.5 text-sm outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500" />
            </div>
            <div>
              <label class="block text-sm font-medium text-slate-700 mb-1">新密码</label>
              <input v-model="changePwdForm.newPassword" type="password" required minlength="4" placeholder="输入新密码" class="w-full border border-slate-300 rounded-lg px-3 py-2.5 text-sm outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500" />
            </div>
            <div>
              <label class="block text-sm font-medium text-slate-700 mb-1">确认新密码</label>
              <input v-model="changePwdForm.confirmPassword" type="password" required minlength="4" placeholder="再次输入新密码" class="w-full border border-slate-300 rounded-lg px-3 py-2.5 text-sm outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500" />
            </div>
            <p v-if="changePwdError" class="text-red-500 text-sm bg-red-50 p-2.5 rounded-lg">{{ changePwdError }}</p>
            <p v-if="changePwdSuccess" class="text-green-600 text-sm bg-green-50 p-2.5 rounded-lg">{{ changePwdSuccess }}</p>
            <button type="submit" :disabled="changePwdLoading" class="w-full bg-gradient-to-r from-blue-600 to-indigo-600 text-white rounded-lg px-4 py-2.5 text-sm font-medium hover:from-blue-700 hover:to-indigo-700 disabled:opacity-50 transition-all shadow-sm">
              {{ changePwdLoading ? "修改中..." : "确认修改" }}
            </button>
          </form>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<style scoped>
.safe-area-bottom { padding-bottom: env(safe-area-inset-bottom, 0px); }
.scrollbar-none::-webkit-scrollbar { display: none; }
.scrollbar-none { -ms-overflow-style: none; scrollbar-width: none; }
</style>