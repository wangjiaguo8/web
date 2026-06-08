<script setup>
import { ref, onMounted } from "vue"
import { api } from "../api/index.js"

const users = ref([])
const error = ref("")

onMounted(() => loadUsers())

async function loadUsers() {
  try {
    const res = await api.getUsers()
    users.value = res.data || []
  } catch (e) {
    error.value = e.message
  }
}

async function removeUser(id) {
  if (!confirm("确认删除该用户？")) return
  try {
    await api.deleteUser(id)
    await loadUsers()
  } catch (e) {
    error.value = e.message
  }
}
</script>

<template>
  <div class="max-w-3xl mx-auto px-4 py-8">
    <h1 class="text-2xl font-bold text-gray-900 mb-6">⚙️ 管理后台</h1>

    <p v-if="error" class="text-red-500 text-sm mb-4">{{ error }}</p>

    <div class="bg-white rounded-lg shadow-sm border">
      <div class="px-4 py-3 border-b bg-gray-50 font-medium text-gray-700 text-sm">
        用户管理
      </div>
      <div v-if="users.length === 0" class="text-center text-gray-400 py-8">
        暂无用户
      </div>
      <div v-else class="divide-y">
        <div v-for="u in users" :key="u.id" class="flex items-center gap-3 px-4 py-3">
          <div class="w-8 h-8 rounded-full bg-blue-100 flex items-center justify-center text-sm font-medium text-blue-600">
            {{ u.username.charAt(0).toUpperCase() }}
          </div>
          <div class="flex-1 min-w-0">
            <p class="text-sm font-medium text-gray-900">{{ u.username }}</p>
            <p class="text-xs text-gray-500">{{ u.role === "ROLE_ADMIN" ? "管理员" : "用户" }} · {{ new Date(u.createdAt).toLocaleString("zh-CN") }}</p>
          </div>
          <button v-if="u.role !== 'ROLE_ADMIN'"
            @click="removeUser(u.id)" class="text-sm text-red-500 hover:text-red-700 px-3 py-1">删除</button>
        </div>
      </div>
    </div>
  </div>
</template>
