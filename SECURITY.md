# 网络安全防御 — 当前状态 & 待改进

> 最后更新: 2026-06-15

---

## 一、已实现的防御措施

### 1. 认证与授权

| 措施 | 说明 | 代码位置 |
|---|---|---|
| JWT 无状态 Token | HMAC-SHA512 签名，24小时过期，无状态 Session | `security/JwtUtil.java` |
| 密码加密存储 | BCrypt 加盐哈希，不存明文 | `config/SecurityConfig.java` |
| 两级角色模型 | `ROLE_USER`(普通用户) / `ROLE_ADMIN`(管理员) | `model/Role.java` |
| 接口方法级权限 | `@PreAuthorize("isAuthenticated()")` / `hasRole('ADMIN')` 注解控制 | 各 Controller |
| URL 路径权限 | 公开路径白名单，其余全部需登录 | `config/SecurityConfig.java` |
| 输入参数校验 | `@Valid` + `@NotBlank` + `@Size` 校验登录/注册参数 | `dto/LoginRequest.java` |

### 2. 文件上传

| 措施 | 说明 |
|---|---|
| 危险扩展名拦截 | `.exe .bat .cmd .sh .msi .scr .dll .vbs .jar` 直接拒绝 |
| UUID 重命名存储 | 文件存储为 `UUID.randomUUID() + 扩展名`，不暴露原始文件名 |
| 路径遍历防护 | 所有文件路径操作都校验 `target.startsWith(uploadDir)` |
| 大小限制 | 单文件 50MB，请求体 55MB（后端 + Nginx 双重限制） |
| 音乐格式白名单 | 仅允许 `.mp3 .wav .ogg .flac .aac .m4a .wma` |

### 3. 数据权限

| 措施 | 说明 |
|---|---|
| 文件归属校验 | 删除时校验当前用户是文件所有者或管理员 |
| 数据隔离 | 普通用户只能看到"自己的文件 + 所有人共享的文件" |
| 管理员独占接口 | `/api/admin/**` 仅 ADMIN 角色可访问 |
| 管理员操作权限 | 文件/音乐/文档批量删除需 ADMIN 角色 |

### 4. HTTP 安全头（Nginx + 后端）

| 响应头 | 值 | 作用 |
|---|---|---|
| `X-Content-Type-Options` | `nosniff` | 防止浏览器 MIME 类型嗅探攻击 |
| `X-Frame-Options` | `DENY` | 防止页面被嵌入 iframe（点击劫持） |
| `X-XSS-Protection` | `1; mode=block` | 启用浏览器内置 XSS 过滤器 |
| `Content-Security-Policy` | `default-src 'self'; ...` | 限制资源加载来源 |

### 5. 错误处理

- 全局统一异常处理(`GlobalExceptionHandler.java`)，所有错误返回 JSON
- 500 错误统一返回 `"服务器内部错误"`，不泄露堆栈细节
- 权限不足返回 403 + `"权限不足"`

### 6. 数据库

- 使用独立数据库用户 `webapp`，非 root 直连
- JPA / Hibernate 自动参数化查询 → 基本免疫 SQL 注入
- 配置 `characterEncoding=UTF-8` 防编码注入

---

## 二、待补充 / 可改进的防御

| # | 缺口 | 风险严重度 | 说明 | 建议方案 |
|---|---|---|---|---|
| 1 | **登录频率限制** | 🔴 高 | 无限制，攻击者可暴力破解密码 | `Bucket4j` 或 Spring Filter 对 `/api/auth/login` 限流(同IP 5次/分钟) |
| 2 | **HTTPS 加密** | 🔴 高 | 通信明文，Token 可被中间人截获 | Nginx 配置 Let's Encrypt SSL 证书 |
| 3 | **文件魔数校验** | 🟡 中 | 攻击者改 .exe 为 .jpg 可绕过扩展名检查 | 上传时读取文件头 4-8 字节校验真实格式 |
| 4 | **文档 XSS** | 🟡 中 | `iframe srcdoc` 直接渲染用户上传的 HTML | 服务端或前端用 `DOMPurify` 清洗后再渲染 |
| 5 | **操作审计日志** | 🟡 中 | 无法追溯谁上传/删除了什么文件 | 业务层加 AOP 切面记录操作日志到数据库 |
| 6 | **MySQL SSL** | 🟢 低 | `useSSL=false` 明文传输 | 生产环境改为 `true` 并配置证书 |
| 7 | **CSRF** | 🟢 低 | 已禁用(JWT 无状态场景风险可接受) | 保持现状，不做更改 |

---

## 三、部署安全 Checklist

- [ ] Nginx 配置 SSL 证书，强制 HTTPS
- [ ] `application.yml` 中 `app.jwt.secret` 改为环境变量注入
- [ ] `app.upload.dir` 改为上传目录绝对路径，不放在项目目录下
- [ ] MySQL `webapp` 用户密码改为强密码，从环境变量读取
- [ ] 关闭 Spring Boot 的 `/actuator` 端点
- [ ] Nginx 配置 `client_max_body_size` 与后端一致
- [ ] 启用 Linux 防火墙，仅开放 80/443 端口
- [ ] 定期轮换 JWT Secret 和数据库密码

---

> ⚠️ 本项目适合功能完成后、上线前逐一补齐上述高优先级安全措施。