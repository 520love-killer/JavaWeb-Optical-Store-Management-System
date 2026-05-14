# 部署说明

本文档说明如何将眼镜店经营管理系统部署到本地或云服务器。

## 一、本地部署

### 1. 环境准备

建议安装：

```text
JDK 17+
Maven 3.8+
MySQL 8.0
Redis 6/7
```

确认版本：

```bash
java -version
mvn -version
mysql --version
redis-server --version
```

### 2. 初始化数据库

```bash
mysql -u root -p --default-character-set=utf8mb4 < sql/optical_shop.sql
```

数据库名：

```text
optical_shop
```

### 3. 配置数据库

项目默认从环境变量读取数据库配置：

```bash
MYSQL_HOST=localhost
MYSQL_PORT=3306
MYSQL_DATABASE=optical_shop
MYSQL_USERNAME=root
MYSQL_PASSWORD=your_mysql_password
```

也可以参考：

```text
src/main/resources/application-example.yml
```

本地开发建议创建 `src/main/resources/application-local.yml`，该文件已经加入 `.gitignore`。

### 4. 配置 Redis

默认 Redis 地址：

```text
127.0.0.1:6379
```

本地可以无密码。云服务器建议设置密码，并通过环境变量配置：

```bash
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=your_redis_password
```

### 5. 启动后端

```bash
mvn clean package
mvn spring-boot:run
```

或者：

```bash
java -jar target/optical-shop-system-1.0.0.jar
```

访问：

```text
http://localhost:8080
```

### 6. 前端说明

本项目是 Thymeleaf 前后端不分离项目，没有独立前端工程，不需要执行 `npm install`。

页面模板位于：

```text
src/main/resources/templates
```

静态资源位于：

```text
src/main/resources/static
```

## 二、Docker Compose 部署

项目提供了：

```text
Dockerfile
docker-compose.yml
nginx.conf
```

启动：

```bash
docker compose up -d --build
```

查看日志：

```bash
docker compose logs -f app
```

停止：

```bash
docker compose down
```

> Docker Compose 中的密码是示例值，正式部署请使用 `.env` 覆盖，不要把 `.env` 提交到 GitHub。

## 三、云服务器部署

推荐系统：

```text
Ubuntu 22.04 / CentOS 7+
```

推荐组件：

```text
JDK 17
MySQL 8
Redis
Nginx
```

### 1. 安装基础环境

Ubuntu 示例：

```bash
sudo apt update
sudo apt install -y openjdk-17-jdk mysql-server redis-server nginx maven
```

启动服务：

```bash
sudo systemctl enable mysql redis-server nginx
sudo systemctl start mysql redis-server nginx
```

### 2. 初始化数据库

```bash
mysql -u root -p --default-character-set=utf8mb4 < sql/optical_shop.sql
```

### 3. 打包项目

```bash
mvn clean package -DskipTests
```

生成 Jar：

```text
target/optical-shop-system-1.0.0.jar
```

### 4. 上传并启动后端

示例目录：

```bash
sudo mkdir -p /opt/optical-store
sudo cp target/optical-shop-system-1.0.0.jar /opt/optical-store/app.jar
```

启动示例：

```bash
cd /opt/optical-store
nohup java -jar app.jar \
  --MYSQL_HOST=127.0.0.1 \
  --MYSQL_PORT=3306 \
  --MYSQL_DATABASE=optical_shop \
  --MYSQL_USERNAME=root \
  --MYSQL_PASSWORD=your_mysql_password \
  --REDIS_HOST=127.0.0.1 \
  --REDIS_PORT=6379 \
  --REDIS_PASSWORD=your_redis_password \
  > app.log 2>&1 &
```

查看日志：

```bash
tail -f /opt/optical-store/app.log
```

### 5. Nginx 反向代理

由于本项目没有独立前端打包产物，Nginx 直接代理 Spring Boot 即可：

```nginx
server {
    listen 80;
    server_name your-domain.com;

    location / {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

检查并重启：

```bash
sudo nginx -t
sudo systemctl restart nginx
```

### 6. 开放端口

建议开放：

```text
80    HTTP 访问
443   HTTPS，可选
22    SSH
```

不建议公网开放：

```text
3306  MySQL
6379  Redis
```

## 四、常见部署问题

### 1. 端口 8080 被占用

```bash
lsof -i:8080
kill -9 进程ID
```

Windows：

```powershell
Get-NetTCPConnection -LocalPort 8080
Stop-Process -Id 进程ID -Force
```

### 2. Redis 连接失败

检查 Redis 是否启动：

```bash
redis-cli ping
```

返回 `PONG` 表示正常。

### 3. 数据库连接失败

检查数据库名、用户名、密码和端口是否正确。注意不要把真实密码提交到 GitHub。
