const API_BASE = "/api"

function getToken() {
  return localStorage.getItem("token")
}

function logoutAndRedirect() {
  localStorage.removeItem("token")
  localStorage.removeItem("username")
  localStorage.removeItem("role")
  localStorage.removeItem("userId")
  window.location.href = "/login"
}

async function request(path, options = {}) {
  const token = getToken()
  const headers = { ...options.headers }
  if (token) headers["Authorization"] = "Bearer " + token
  if (!(options.body instanceof FormData)) {
    headers["Content-Type"] = "application/json"
  }

  const res = await fetch(API_BASE + path, { ...options, headers })

  // Token 过期 → 自动退出
  if (res.status === 401 || res.status === 403) {
    logoutAndRedirect()
    throw new Error("登录已过期，请重新登录")
  }

  const data = await res.json()
  if (!res.ok && !data.success) throw new Error(data.message || "请求失败")
  return data
}

async function authFetch(path, options = {}) {
  const token = getToken()
  if (!token) { logoutAndRedirect(); throw new Error("未登录") }
  const headers = { ...options.headers, "Authorization": "Bearer " + token }
  if (!(options.body instanceof FormData)) {
    headers["Content-Type"] = "application/json"
  }
  const res = await fetch(API_BASE + path, { ...options, headers })
  if (res.status === 401 || res.status === 403) {
    logoutAndRedirect()
    throw new Error("登录已过期，请重新登录")
  }
  const data = await res.json()
  if (!res.ok && !data.success) throw new Error(data.message || "请求失败")
  return data
}

export const api = {
  // Auth
  login(username, password) {
    return request("/auth/login", {
      method: "POST",
      body: JSON.stringify({ username, password }),
    })
  },
  register(username, password) {
    return request("/auth/register", {
      method: "POST",
      body: JSON.stringify({ username, password }),
    })
  },
  getMe() {
    return request("/auth/me")
  },
  changePassword(oldPassword, newPassword) {
    return request("/auth/change-password", {
      method: "PUT",
      body: JSON.stringify({ oldPassword, newPassword }),
    })
  },

  // Files
  uploadFile(file, shared = true) {
    const fd = new FormData()
    fd.append("file", file)
    fd.append("shared", shared ? "true" : "false")
    return request("/files/upload", { method: "POST", body: fd })
  },
  getFiles() {
    return request("/files")
  },
  getDownloadUrl(id) {
    const token = getToken()
    return API_BASE + "/files/" + id + "/download" + (token ? "?token=" + token : "")
  },
  async downloadFile(id, filename) {
    const url = api.getDownloadUrl(id)
    const res = await fetch(url)
    if (res.status === 401 || res.status === 403) { logoutAndRedirect(); return }
    const blob = await res.blob()
    const a = document.createElement("a")
    a.href = URL.createObjectURL(blob)
    a.download = filename || "download"
    a.click()
    URL.revokeObjectURL(a.href)
  },
  deleteFile(id) {
    return request("/files/" + id, { method: "DELETE" })
  },
  deleteFiles(ids) {
    return request("/files/batch/delete", { method: "POST", body: JSON.stringify({ ids }) })
  },
  downloadFiles(ids) {
    const token = getToken()
    return fetch(API_BASE + "/files/batch/download?token=" + token, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ ids })
    }).then(res => {
      if (res.status === 401 || res.status === 403) { logoutAndRedirect(); throw new Error("登录已过期") }
      return res.blob()
    }).then(blob => {
      const a = document.createElement("a")
      a.href = URL.createObjectURL(blob)
      a.download = "batch-download.zip"
      a.click()
      URL.revokeObjectURL(a.href)
    })
  },

  // Music
  uploadMusic(file, title, artist) {
    const fd = new FormData()
    fd.append("file", file)
    if (title) fd.append("title", title)
    if (artist) fd.append("artist", artist)
    return request("/music/upload", { method: "POST", body: fd })
  },
  getMusic() {
    return request("/music")
  },
  getStreamUrl(id) {
    return API_BASE + "/music/" + id + "/stream"
  },
  deleteMusic(id) {
    return request("/music/" + id, { method: "DELETE" })
  },
  deleteMusicBatch(ids) {
    return request("/music/batch", { method: "POST", body: JSON.stringify({ ids }) })
  },

  // Documents
  uploadDoc(file, title) {
    const fd = new FormData()
    fd.append("file", file)
    if (title) fd.append("title", title)
    return request("/documents/upload", { method: "POST", body: fd })
  },
  getDocs() {
    return request("/documents")
  },
  getDoc(id) {
    return request("/documents/" + id)
  },
  deleteDoc(id) {
    return request("/documents/" + id, { method: "DELETE" })
  },

  // Admin
  adminStats() { return authFetch("/admin/stats") },
  adminFiles() { return authFetch("/admin/files") },
  adminMusic() { return authFetch("/admin/music") },
  adminDocuments() { return authFetch("/admin/documents") },
  adminDeleteFile(id) { return authFetch("/admin/files/" + id, { method: "DELETE" }) },
  adminDeleteMusic(id) { return authFetch("/admin/music/" + id, { method: "DELETE" }) },
  adminDeleteDocument(id) { return authFetch("/admin/documents/" + id, { method: "DELETE" }) },
  adminDeleteFiles(ids) { return authFetch("/admin/files/batch", { method: "POST", body: JSON.stringify({ ids }) }) },
  adminDeleteMusic(ids) { return authFetch("/admin/music/batch", { method: "POST", body: JSON.stringify({ ids }) }) },
  adminDeleteDocuments(ids) { return authFetch("/admin/documents/batch", { method: "POST", body: JSON.stringify({ ids }) }) },
  getUsers() { return authFetch("/admin/users") },
  deleteUser(id) { return authFetch("/admin/users/" + id, { method: "DELETE" }) },
  adminChangeUserPassword(id, newPassword) {
    return authFetch("/admin/users/" + id + "/password", {
      method: "PUT",
      body: JSON.stringify({ newPassword }),
    })
  },

  // Chat
  chatSend(messages) {
    return fetch(API_BASE + "/chat", {
      method: "POST",
      headers: { "Content-Type": "application/json", "Authorization": "Bearer " + getToken() },
      body: JSON.stringify({ messages }),
    })
  },
}