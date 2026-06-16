import { createRouter, createWebHistory } from 'vue-router'
import Home from './views/Home.vue'
import Login from './views/Login.vue'
import Files from './views/Files.vue'
import Music from './views/Music.vue'
import Docs from './views/Docs.vue'
import Admin from './views/Admin.vue'
import Chat from './views/Chat.vue'

const routes = [
  { path: '/', name: 'Home', component: Home },
  { path: '/login', name: 'Login', component: Login },
  { path: '/files', name: 'Files', component: Files, meta: { requiresAuth: true } },
  { path: '/music', name: 'Music', component: Music },
  { path: '/docs', name: 'Docs', component: Docs, meta: { requiresAuth: true } },
  { path: '/admin', name: 'Admin', component: Admin, meta: { requiresAuth: true, requiresAdmin: true } },
  { path: '/chat', name: 'Chat', component: Chat, meta: { requiresAuth: true } },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
