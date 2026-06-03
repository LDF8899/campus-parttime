# 🚀 校园兼职管理系统 - 部署指南

> 本文档适用于：下载项目压缩包后，在本地环境（非 Docker）快速部署上线。

---

## 📋 环境要求

| 软件 | 版本要求 | 说明 |
|------|----------|------|
| **JDK** | 17+ | 推荐 JDK 17 LTS |
| **Maven** | 3.8+ | 用于后端打包 |
| **Node.js** | 18+ | 推荐 LTS 版本 |
| **npm** | 9+ | 随 Node.js 安装 |
| **MySQL** | 8.0+ | 数据库服务 |

---

## 一、安装环境（如已安装可跳过）

### 1.1 安装 JDK 17

**Windows：**
```bash
# 方式一：使用 winget
winget install Microsoft.OpenJDK.17

# 方式二：手动下载
# 访问 https://adoptium.net/ 下载 JDK 17 安装包
```

**macOS：**
```bash
brew install openjdk@17
```

**Linux (Ubuntu/Debian)：**
```bash
sudo apt update
sudo apt install openjdk-17-jdk
```

验证安装：
```bash
java -version
# 输出：openjdk version "17.x.x" 即成功
```

### 1.2 安装 Maven

**Windows：**
```bash
winget install Apache.Maven
```

**macOS：**
```bash
brew install maven
```

**Linux：**
```bash
sudo apt install maven
```

验证安装：
```bash
mvn -version
```

### 1.3 安装 Node.js

**Windows：**
```bash
winget install OpenJS.NodeJS.LTS
```

**macOS：**
```bash
brew install node@20
```

**Linux：**
```bash
curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
sudo apt install nodejs
```

验证安装：
```bash
node -v
npm -v
```

### 1.4 安装 MySQL 8.0

**Windows：**
```bash
# 下载 MySQL Installer
# https://dev.mysql.com/downloads/installer/
# 安装时设置 root 密码为 root123（或自行修改配置文件）
```

**macOS：**
```bash
brew install mysql@8.0
brew services start mysql@8.0
```

**Linux：**
```bash
sudo apt update
sudo apt install mysql-server
sudo systemctl start mysql
sudo systemctl enable mysql

# 设置 root 密码
sudo mysql_secure_installation
```

验证安装：
```bash
mysql --version
# 输出：mysql Ver 8.0.x 即成功
```

---

## 二、配置数据库

### 2.1 启动 MySQL 服务

```bash
# Windows（以管理员身份运行 CMD）
net start mysql80

# macOS
brew services start mysql

# Linux
sudo systemctl start mysql
```

### 2.2 创建数据库并导入数据

**方式一：使用命令行**
```bash
# 进入项目 sql 目录
cd campus-parttime/sql

# 导入数据库（默认端口 3306，密码 root123）
mysql -u root -proot123 < campus_parttime.sql
```

**方式二：使用 Navicat / DBeaver 等工具**
1. 新建连接 → 输入 root / root123
2. 右键连接 → 运行 SQL 文件
3. 选择 `sql/campus_parttime.sql`
4. 点击开始执行

### 2.3 验证数据库

```bash
mysql -u root -proot123 -e "SHOW DATABASES; USE campus_parttime; SHOW TABLES;"
```

应看到以下表：
```
+----------------------------+
| Tables_in_campus_parttime  |
+----------------------------+
| ai_audit_log               |
| application                |
| evaluation                 |
| job                        |
| user                       |
+----------------------------+
```

---

## 三、配置后端

### 3.1 修改数据库连接（如需要）

如果你的 MySQL 不是默认配置，需要修改数据库连接参数。

编辑文件：`backend/src/main/resources/application.yml`

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/campus_parttime?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8&allowPublicKeyRetrieval=true
    username: root
    password: root123    # ← 改成你的密码
```

> **注意**：默认端口是 3307（Docker），本地 MySQL 通常是 **3306**，需要修改！

### 3.2 打包后端

```bash
cd backend

# 跳过测试打包
mvn clean package -DskipTests
```

打包成功后会生成：
```
backend/target/parttime-0.0.1-SNAPSHOT.jar
```

### 3.3 启动后端

**方式一：直接运行**
```bash
java -jar backend/target/parttime-0.0.1-SNAPSHOT.jar
```

**方式二：后台运行（Linux/macOS）**
```bash
nohup java -jar backend/target/parttime-0.0.1-SNAPSHOT.jar > app.log 2>&1 &
echo $! > app.pid
```

**方式三：后台运行（Windows）**
```bash
start javaw -jar backend/target/parttime-0.0.1-SNAPSHOT.jar
```

启动成功标志：
```
Started ParttimeApplication in X.XX seconds
Tomcat started on port 19080 (http)
```

后端运行在：`http://localhost:19080`

---

## 四、配置前端

### 4.1 安装依赖

```bash
cd frontend
npm install
```

### 4.2 打包前端

```bash
npm run build
```

打包成功后生成 `frontend/dist/` 目录，包含：
```
dist/
├── index.html
├── assets/
│   ├── index-xxx.js
│   └── index-xxx.css
└── favicon.ico
```

### 4.3 部署前端

**方式一：使用 Nginx（推荐）**

安装 Nginx：
```bash
# Windows
winget install Nginx.Nginx

# macOS
brew install nginx

# Linux
sudo apt install nginx
```

配置 Nginx，编辑 `nginx.conf`：
```nginx
server {
    listen 80;
    server_name localhost;

    # 前端静态文件
    location / {
        root D:/X/jia/frontend/dist;  # ← 改成你的实际路径
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    # 反向代理后端 API
    location /api/ {
        proxy_pass http://localhost:19080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

启动 Nginx：
```bash
# 测试配置
nginx -t

# 启动
nginx

# 重新加载配置
nginx -s reload
```

访问：`http://localhost`

---

**方式二：使用 Node.js 静态服务器（快速测试）**

```bash
# 安装 serve
npm install -g serve

# 启动静态服务
serve -s frontend/dist -l 80
```

> ⚠️ 注意：这种方式无法代理 API 请求，仅适合测试前端页面。

---

**方式三：使用后端直接托管（最简单）**

修改后端配置 `application.yml`，添加静态资源路径：
```yaml
spring:
  web:
    resources:
      static-locations: file:./frontend/dist
```

将 `frontend/dist` 目录复制到后端 jar 同级目录，然后重启后端即可通过 `http://localhost:19080` 访问。

---

## 五、一键启动脚本（可选）

### Windows 启动脚本 `start.bat`

```batch
@echo off
echo ==============================
echo 校园兼职管理系统 - 启动脚本
echo ==============================

echo [1/2] 启动后端...
start javaw -jar backend\target\parttime-0.0.1-SNAPSHOT.jar

echo [2/2] 启动前端...
cd frontend
start npm run dev

echo.
echo 启动完成！
echo 前端: http://localhost:5173
echo 后端: http://localhost:19080
echo.
pause
```

### Linux/macOS 启动脚本 `start.sh`

```bash
#!/bin/bash

echo "=============================="
echo "校园兼职管理系统 - 启动脚本"
echo "=============================="

# 启动后端
echo "[1/2] 启动后端..."
nohup java -jar backend/target/parttime-0.0.1-SNAPSHOT.jar > backend.log 2>&1 &
echo $! > backend.pid

# 启动前端
echo "[2/2] 启动前端..."
cd frontend
npm run dev &

echo ""
echo "启动完成！"
echo "前端: http://localhost:5173"
echo "后端: http://localhost:19080"
echo ""
```

### 停止脚本 `stop.sh`（Linux/macOS）

```bash
#!/bin/bash

echo "停止后端..."
if [ -f backend.pid ]; then
    kill $(cat backend.pid)
    rm backend.pid
    echo "后端已停止"
else
    echo "未找到后端进程"
fi

echo "停止前端..."
pkill -f "npm run dev"
echo "前端已停止"
```

---

## 六、测试账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | 123456 | 预置账号，可直接登录 |
| 学生 | zhangsan | 123456 | 种子数据账号 |
| 学生 | lisi | 123456 | 种子数据账号 |
| 商家 | kfc_campus | 123456 | 已审核通过 |
| 商家 | luckin_coffee | 123456 | 已审核通过 |

---

## 七、常见问题

### Q1: 数据库连接失败
```
Communications link failure
```
**解决方案：**
1. 检查 MySQL 是否启动：`mysql -u root -proot123`
2. 检查端口是否正确（本地通常是 3306，不是 3307）
3. 检查密码是否正确

### Q2: 后端端口被占用
```
Web server failed to start. Port 19080 was already in use
```
**解决方案：**
```bash
# Windows 查找占用端口的进程
netstat -ano | findstr 19080

# Linux/macOS
lsof -i :19080

# 修改 application.yml 中的端口号
server:
  port: 19081  # 改成其他端口
```

### Q3: 前端 npm install 报错
```
npm ERR! code ERESOLVE
```
**解决方案：**
```bash
npm install --legacy-peer-deps
```

### Q4: Maven 下载依赖慢
**解决方案：** 配置阿里云镜像

创建/编辑 `~/.m2/settings.xml`：
```xml
<settings>
  <mirrors>
    <mirror>
      <id>aliyun</id>
      <mirrorOf>central</mirrorOf>
      <url>https://maven.aliyun.com/repository/public</url>
    </mirror>
  </mirrors>
</settings>
```

### Q5: 前端打包后访问空白
**解决方案：**
1. 检查 `dist` 目录是否存在
2. 检查 Nginx 配置路径是否正确
3. 检查浏览器控制台是否有报错

### Q6: API 请求 404
**解决方案：**
1. 确认后端已启动（访问 `http://localhost:19080`）
2. 确认 Nginx 反向代理配置正确
3. 检查请求路径是否包含 `/api` 前缀

---

## 八、项目结构

```
campus-parttime/
├── sql/
│   └── campus_parttime.sql     # 数据库脚本（结构+数据）
├── backend/                    # Spring Boot 后端
│   ├── pom.xml
│   ├── src/                    # 源代码
│   └── target/                 # 打包输出目录
│       └── parttime-0.0.1-SNAPSHOT.jar
├── frontend/                   # Vue 3 前端
│   ├── package.json
│   ├── src/                    # 源代码
│   └── dist/                   # 打包输出目录
│       ├── index.html
│       └── assets/
├── DEPLOY.md                   # 本文档
└── README.md                   # 项目说明
```

---

## 九、端口说明

| 服务 | 端口 | 说明 |
|------|------|------|
| MySQL | 3306 | 数据库（本地默认） |
| 后端 API | 19080 | Spring Boot 服务 |
| 前端开发 | 5173 | Vite 开发服务器 |
| 前端生产 | 80 | Nginx 服务 |

---

## 十、生产环境建议

1. **修改数据库密码**：不要使用默认的 `root123`
2. **修改 JWT 密钥**：修改 `application.yml` 中的 `jwt.secret`
3. **关闭调试日志**：将 MyBatis 日志级别改为 WARN
4. **配置 HTTPS**：使用 Let's Encrypt 免费证书
5. **定期备份数据库**：使用 `mysqldump` 定时备份

```bash
# 数据库备份命令
mysqldump -u root -p campus_parttime > backup_$(date +%Y%m%d).sql
```

---

> 📧 如有问题，请提交 Issue 或联系开发者。
