#!/bin/bash
# 部署脚本 - 在服务器上运行
set -e

echo "===== 部署个人网站 ====="

# 1. 导入数据库
echo "[1/4] 导入数据库..."
mysql -u root -p < personal_web.sql

# 2. 部署前端
echo "[2/4] 部署前端..."
mkdir -p /var/www/personal-web
cp -r dist /var/www/personal-web/
cp nginx.conf /etc/nginx/conf.d/personal-web.conf
nginx -s reload

# 3. 部署后端
echo "[3/4] 部署后端..."
mkdir -p /opt/personal-web
cp backend/target/web-backend-1.0.0.jar /opt/personal-web/

# 4. 启动后端（systemd 服务）
echo "[4/4] 启动后端服务..."
cat > /etc/systemd/system/personal-web.service << 'SERVICE'
[Unit]
Description=Personal Web Backend
After=network.target mysql.service

[Service]
Type=simple
User=www-data
WorkingDirectory=/opt/personal-web
ExecStart=/usr/bin/java -jar web-backend-1.0.0.jar
Restart=on-failure
RestartSec=5

[Install]
WantedBy=multi-user.target
SERVICE

systemctl daemon-reload
systemctl enable personal-web
systemctl start personal-web

echo "===== 部署完成 ====="
echo "访问 http://服务器IP"
