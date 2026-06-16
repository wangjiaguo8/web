# 部署指南

> 项目路径: `E:\demo\web`
> 构建时间: 2026-06-16

---

## 前置条件

| 组件 | 版本要求 |
|---|---|
| JDK | 21+ |
| MySQL | 8.0+ |
| Nginx | 任意稳定版 |
| Node.js | 18+ (仅构建时需要) |

---

## 1. 构建

### 1.1 后端 JAR

```bash
cd E:\demo\web\backend
mvn package -DskipTests
# 产物: target/web-backend-1.0.0.jar
```

### 1.2 前端静态文件

```bash
cd E:\demo\web
npm install
npm run build
# 产物: dist/ 目录
```

---

## 2. 部署到服务器

### 2.1 上传文件到服务器

将以下文件上传到服务器 `/var/wjg/myweb/`：

```
web-backend-1.0.0.jar
dist/          (整个目录)
personal_web.sql
nginx.conf
logo.jpg
```

### 2.2 导入数据库

```bash
mysql -u root -p < personal_web.sql
```

> 默认管理员: `wjgroot` / `qwer`

### 2.3 配置数据库连接

编辑后端配置文件 `application.yml`（打包前修改或解压 JAR 后修改），主要参数：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/personal_web?useSSL=true&serverTimezone=Asia/Shanghai&characterEncoding=UTF-8
    username: webapp
    password: <你的数据库密码>
```

打包前修改文件位置: `backend/src/main/resources/application.yml`

### 2.4 部署前端

```bash
mkdir -p /var/wjg/myweb
cp -r dist/* /var/wjg/myweb/
cp logo.jpg /var/wjg/myweb/
```

### 2.5 配置 Nginx

```bash
cp nginx.conf /etc/nginx/conf.d/personal-web.conf
# 修改 nginx.conf 中的 root 路径为 /var/wjg/myweb
nginx -s reload
```

标准 `nginx.conf` 内容：

```nginx
server {
    listen 80;
    server_name _;

    root /var/wjg/myweb;
    index index.html;

    location /api/ {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        client_max_body_size 60M;
    }

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /assets/ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }

    add_header X-Content-Type-Options "nosniff" always;
    add_header X-Frame-Options "DENY" always;
    add_header X-XSS-Protection "1; mode=block" always;
}
```

### 2.6 启动后端

#### 方式一：直接启动（测试用）

```bash
cd /var/wjg/myweb
java -jar web-backend-1.0.0.jar &
```

#### 方式二：systemd 服务（推荐）

```bash
cat > /etc/systemd/system/personal-web.service << 'EOF'
[Unit]
Description=Personal Web Backend
After=network.target mysql.service

[Service]
Type=simple
User=www-data
WorkingDirectory=/var/wjg/myweb
ExecStart=/usr/bin/java -jar /var/wjg/myweb/web-backend-1.0.0.jar
Restart=on-failure
RestartSec=5

[Install]
WantedBy=multi-user.target
EOF

systemctl daemon-reload
systemctl enable personal-web
systemctl start personal-web
```

### 2.7 验证

```bash
# 检查后端
curl http://localhost:8080/api/auth/me
# 返回: {"success":false,"message":"未登录","data":null}

# 检查前端
curl http://localhost
# 返回: HTML 页面
```

---

## 3. 管理员操作

| 账号 | 密码 |
|---|---|
| `wjgroot` | `qwer` |

登录后访问 `/admin` 进入管理后台：
- 概览：系统数据统计
- 用户：查看/删除用户、重置用户密码
- 文件：查看全部文件、批量删除
- 音乐：查看全部音乐、批量删除
- 文档：查看全部文档、批量删除

---

## 4. 常见问题

### 4.1 端口被占用

```bash
# 查看端口占用
lsof -i :8080
# 或
netstat -tlnp | grep 8080
```

### 4.2 数据库连接失败

检查 `application.yml` 中的数据库用户名/密码是否正确，以及 MySQL 是否允许远程连接。

### 4.3 上传文件大小限制

修改两个地方：
1. `application.yml`: `spring.servlet.multipart.max-file-size`
2. `nginx.conf`: `client_max_body_size`

### 4.4 修改 JWT Secret

编辑 `application.yml`，修改 `app.jwt.secret` 为新的 Base64 编码密钥（至少 32 字节）：
```bash
# Linux 生成密钥
echo -n "your-secret-key-at-least-32-chars-long!!" | base64
```