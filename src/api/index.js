const API_BASE = "/api"

function getToken() {
  return localStorage.getItem("token")
}

async function request(path, options = {}) {
  const token = getToken()
  const headers = { ...options.headers }
  if (token) headers["Authorization"] = "Bearer " + token
  if (!(options.body instanceof FormData)) {
    headers["Content-Type"] = "application/json"
  }

  const res = await fetch(API_BASE + path, { ...options, headers })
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

  // Files
  uploadFile(file) {
    const fd = new FormData()
    fd.append("file", file)
    return request("/files/upload", { method: "POST", body: fd })
  },
  getFiles() {
    return request("/files")
  },
  getDownloadUrl(id) {
    const token = getToken()
    return API_BASE + "/files/" + id + "/download" + (token ? "?token=" + token : "")
  },
  async downloadFile(id) {
    const url = api.getDownloadUrl(id)
    const res = await fetch(url)
    const blob = await res.blob()
    const a = document.createElement("a")
    a.href = URL.createObjectURL(blob)
    a.download = ""
    a.click()
    URL.revokeObjectURL(a.href)
  },
  deleteFile(id) {
    return request("/files/" + id, { method: "DELETE" })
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
  getUsers() {
    return request("/admin/users")
  },
  deleteUser(id) {
    return request("/admin/users/" + id, { method: "DELETE" })
  },
}
