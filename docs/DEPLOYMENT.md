# 星辰健康管理系统 — 开发部署文档

> 适用版本：v3.9.2 ｜ 适用系统：Windows / Linux / macOS
> 本文覆盖：环境准备 → 数据库初始化 → 后端配置与启动 → 双前端启动 → 生产部署 → 常见问题

---

## 目录

1. [环境准备](#一环境准备)
2. [数据库初始化](#二数据库初始化)
3. [后端配置与启动](#三后端配置与启动)
4. [前端配置与启动](#四前端配置与启动)
5. [生产环境部署](#五生产环境部署)
6. [环境变量一览](#六环境变量一览)
7. [常见问题排查](#七常见问题排查)

---

## 一、环境准备

### 1.1 硬件与软件要求

| 项目 | 最低要求 | 推荐配置 |
|------|---------|---------|
| CPU | 2 核 | 4 核 |
| 内存 | 4 GB | 8 GB |
| 磁盘 | 10 GB 可用 | 20 GB 可用 |

| 软件 | 版本 | 说明 |
|------|------|------|
| JDK | 17+ | **必须 17 及以上**（Spring Boot 4.0 要求），推荐 JDK 21 |
| Node.js | 18+ | 双前端均要求，推荐 20 LTS |
| Maven | 3.8+ | 后端构建 |
| MySQL | 8.0+ | 数据库，建议修改默认密码 |
| Redis | 6.0+ | Token 存储 / 缓存 / 会话，**必装**（系统强依赖） |
| Git | 最新 | 可选 |

### 1.2 Windows 安装要点

```powershell
# 验证环境
java -version      # 需 17+
node -v            # 需 18+
mvn -v             # 需 3.8+
mysql --version    # 需 8.0+
redis-cli ping     # 返回 PONG 表示 Redis 可用
```

- Windows 下 Redis 可使用 [tporadowski/redis](https://github.com/tporadowski/redis/releases)（5.x 兼容可用）或 Memurai（6.x 兼容）
- Redis 不在 PATH 时，可直接运行仓库根目录的 `一键启动.bat`（自动检测启动 MySQL 与 Redis）

### 1.3 建议的注意事项

- MySQL 服务名称一般为 `MySQL80`（Windows 服务）
- 开发环境前后端通过 Vite 代理打通，**无需**处理浏览器跨域；
  生产环境由 Nginx 统一反代，也**无需**跨域配置

---

## 二、数据库初始化

### 2.1 创建数据库

```sql
CREATE DATABASE `ry-vue` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `ry-vue`;
```

> 数据库名称是后端默认配置（`ry-vue`）。若要使用其他名称，需同步修改后端配置（见第三节）。

### 2.2 按顺序执行初始化脚本

按以下顺序执行（后续脚本依赖前面脚本建立的表结构）：

| 顺序 | 脚本（位于 `XingChen-Vue/sql/`） | 内容 |
|------|--------------------------------|------|
| 1 | `ry_20260321.sql` | 核心框架表 + 初始数据（用户/角色/菜单/字典等） |
| 2 | `points_log.sql` | 积分流水表 `sys_points_log` |
| 3 | `redemption.sql` | 给 `sys_user` 加积分余额字段 + 兑换订单表 `sys_redemption` |
| 4 | `task.sql` | 任务派发表 `sys_task` + 任务申诉表 `sys_task_appeal` |
| 5 | `quartz.sql` | Quartz 定时任务表 |

命令行方式示例：

```bash
cd XingChen-Vue/sql

# Linux / macOS / Git Bash
mysql -u root -p ry-vue < ry_20260321.sql
mysql -u root -p ry-vue < points_log.sql
mysql -u root -p ry-vue < redemption.sql
mysql -u root -p ry-vue < task.sql
mysql -u root -p ry-vue < quartz.sql
```

### 2.3 验证初始化结果

```sql
USE `ry-vue`;
SHOW TABLES;                          -- 应包含 sys_user、sys_points_log、sys_task 等
SELECT user_id, user_name, points FROM sys_user;  -- admin 积分默认 500
```

### 2.4 初始账号

| 账号 | 密码 | 角色 |
|------|------|------|
| `admin` | `admin123` | 超级管理员 |
| `ry` | `admin123` | 测试账号 |

> ⚠️ 生产环境首次登录后**必须立即修改密码**，或直接删除 `ry` 测试账号。

---

## 三、后端配置与启动

### 3.1 配置文件位置

```
XingChen-Vue/xingchen-admin/src/main/resources/
├── application.yml              # 主配置（端口、Redis、Token、AI、XSS 等）
├── application-druid.yml        # 数据源配置（MySQL 连接、Druid 监控）
├── application-local.yml.example  # 本地密钥配置模板（提交到仓库）
└── application-local.yml        # 本地真实密钥（gitignore，不入库）
```

> 仓库中的 `application-local.yml` 已被 `.gitignore` 屏蔽。
> 首次运行请复制示例文件：`cp application-local.yml.example application-local.yml`，
> 然后在 `application-local.yml` 中填入你的真实密钥。

### 3.2 数据库连接配置（application-druid.yml）

默认值（已支持环境变量覆盖，可直接使用默认值启动）：

```yaml
spring:
    datasource:
        druid:
            master:
                url: jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:ry-vue}?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8
                username: ${DB_USERNAME:root}
                password: ${DB_PASSWORD:123456}
```

方式 A：直接修改文件中的默认值；
方式 B：通过环境变量覆盖（推荐，配置文件保持安全默认）：

```bash
export DB_HOST=localhost DB_PORT=3306 DB_NAME=ry-vue DB_USERNAME=root DB_PASSWORD=你的密码
```

### 3.3 Redis 配置（application.yml）

```yaml
spring:
  data:
    redis:
      host: localhost    # Redis 地址
      port: 6379         # 默认端口
      password:          # Redis 密码（本地无密码则留空）
```

> Redis 密码同样可改用 `${REDIS_PASSWORD:}` 环境变量形式覆盖（需自行修改注入方式）。

### 3.4 AI 助手配置（可选，不影响系统其他功能）

管理后台与本地图标助手使用火山方舟（豆包大模型）。**API Key 绝不能写进 `application.yml` 等入库文件**，有两种安全注入方式：

**方式 A（推荐）：环境变量**

```bash
export ARK_API_KEY=ark-xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxx   # 你的方舟 Key
export ARK_MODEL=doubao-seed-2-0-mini-260215              # 可选：模型覆盖
```

Windows PowerShell 对应：`$env:ARK_API_KEY="ark-xxxx"`

**方式 B：不入库的 application-local.yml**

复制 `application-local.yml.example` → `application-local.yml`，填入：

```yaml
ai:
  ark:
    api-key: ark-xxxxxxxx     # 真实 Key，此文件不入库
```

> 未配置 Key 时系统正常启动，调用 AI 接口会返回"请配置 API Key"的提示。

### 3.5 Token 密钥（生产环境必改）

`application.yml` 中的 `token.secret` 是 JWT 签名密钥，**生产环境必须改为随机字符串（≥24 位）**：

```yaml
token:
  secret: 把这里替换为随机长字符串例如3Xj8kLpQ2vRm9sYb1wZn4Cd6
```

### 3.6 构建与启动

```bash
cd XingChen-Vue

# 构建（首次会下载依赖）
mvn clean package -DskipTests

# 启动
java -jar xingchen-admin/target/xingchen-admin.jar

# Windows 也可双击根目录「一键启动.bat」完成 MySQL/Redis 检查 + 后端启动
```

成功标志：控制台输出 `( ♥◠‿◠)ﾉﾞ  XingChen启动成功`，且无 `ERROR` 日志。

验证：

```bash
curl http://localhost:8080/captchaImage
# 返回 JSON（含 img/captchaEnabled）即后端正常
```

### 3.7 默认端口

| 服务 | 端口 |
|------|------|
| 后端 Spring Boot | 8080 |
| Druid 监控面板 | http://localhost:8080/druid （账号 xingchen / 123456，生产必改） |
| Swagger 文档 | http://localhost:8080/swagger-ui.html （默认仅开放 tool 模块） |

---

## 四、前端配置与启动

### 4.1 管理后台前端（XingChen-Vue3）

```bash
cd XingChen-Vue3
npm install          # 首次安装依赖
npm run dev          # 开发模式，端口 5173
npm run build:prod   # 生产构建，输出 dist/
```

- 开发地址：http://localhost:5173
- 开发代理已配置：`/dev-api` → `http://localhost:8080`（免跨域）
- 环境文件：`.env.development` / `.env.production`（仅定义 `VITE_APP_BASE_API = /dev-api`、`/prod-api`，无敏感信息）

### 4.2 用户前台前端（xingchen-ui-user）

```bash
cd xingchen-ui-user
npm install
npm run dev          # 开发模式，端口 81（vite.config.js 中指定）
npm run build:prod   # 生产构建
```

- 开发地址：http://localhost:81
- 开发代理：`/dev-api` → `http://localhost:8080`

### 4.3 登录验证

| 端 | 地址 | 账号 |
|----|------|------|
| 管理后台 | http://localhost:5173 | admin / admin123 |
| 用户前台 | http://localhost:81 | 注册新账号，或用 ry / admin123 |

---

## 五、生产环境部署

### 5.1 Linux 部署（推荐 Nginx 反代架构）

```
                 ┌── Nginx (80/443)
                 │   ├── /  → admin-ui 静态文件（XingChen-Vue3/dist）
                 │   ├── /user → user-ui 静态文件（xingchen-ui-user/dist）
                 │   └── /prod-api、/user-api → http://127.0.0.1:8080
                 │
后端 jar（systemd 守护）→ MySQL → Redis
```

**后端部署：**

```bash
# 构建
mvn clean package -DskipTests -f XingChen-Vue/pom.xml

# systemd 服务文件示例 /etc/systemd/system/xingchen.service
[Unit]
Description=XingChen Health System
After=network.target mysql.service redis.service

[Service]
WorkingDirectory=/opt/xingchen
ExecStart=/usr/bin/java -DARK_API_KEY=%{ARK_API_KEY} -jar /opt/xingchen/xingchen-admin.jar
Environment=ARK_API_KEY=你的真实Key      # 或用 secrets 文件管理
Environment=DB_HOST=127.0.0.1 DB_NAME=ry-vue DB_USERNAME=xingchen DB_PASSWORD=数据库密码
Environment=DRUID_CONSOLE_PWD=强密码
Restart=always
RestartSec=5
User=xingchen

[Install]
WantedBy=multi-user.target

# 启动
systemctl daemon-reload && systemctl enable xingchen --now
```

**Nginx 配置要点：**

```nginx
server {
    listen 80;
    server_name your-domain.com;

    # 管理后台
    location / {
        root /opt/xingchen/admin-ui;
        try_files $uri $uri/ /index.html;
    }
    # 用户前台（按需挂子路径或独立域名）
    location /user {
        root /opt/xingchen/user-ui;
        try_files $uri $uri/ /user/index.html;
    }
    # 后端 API
    location /prod-api/ {
        proxy_pass http://127.0.0.1:8080/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_read_timeout 300s;     # AI SSE 需要
        proxy_buffering off;          # AI SSE 流式必需
    }
    location /user-api/ {
        proxy_pass http://127.0.0.1:8080/;
        proxy_set_header Host $host;
        proxy_read_timeout 300s;
        proxy_buffering off;
    }
    # 上传文件路径（后端 xingchen.profile 指向目录）
    location /profile/ {
        alias /home/xingchen/uploadPath/;
    }
}
```

> ⚠️ SSE 流式（AI 流式对话）必须 `proxy_buffering off` 并放宽 `proxy_read_timeout`。

**生产安全清单：**

- [ ] 修改 `token.secret` 为随机长字符串
- [ ] 修改 Druid 控制台密码（`DRUID_CONSOLE_PWD`），生产建议直接关闭监控台（`statViewServlet.enabled: false`）
- [ ] 修改 MySQL 密码，应用专用账号只授最小权限
- [ ] 启用 HTTPS（Let's Encrypt / 商业证书）
- [ ] Redis 若暴露外网：设置密码 `requirepass` + 仅监听内网
- [ ] 生产关闭 Swagger / Druid / devtools（`spring.devtools.restart.enabled: false`）
- [ ] AI Key 通过环境变量注入，确认 grep 仓库无真实 Key：`git grep ark-`
- [ ] 默认账号 admin 改强密码，删除 ry 测试账号

### 5.2 Windows 服务器部署

1. 构建产物拷贝到服务器（jar + 两个 dist 目录）
2. 用 NSSM 或计划任务注册后端 jar 为 Windows 服务
3. Windows 版 Nginx 按上述配置反向代理
4. 环境变量通过「系统属性 → 环境变量」全局设置（ARK_API_KEY 等）

---

## 六、环境变量一览

| 变量 | 默认值 | 用途 |
|------|--------|------|
| `ARK_API_KEY` | 空 | 火山方舟 AI Key（AI 助手必需） |
| `ARK_MODEL` | doubao-seed-2-0-mini-260215 | AI 模型覆盖 |
| `DB_HOST` | localhost | MySQL 地址 |
| `DB_PORT` | 3306 | MySQL 端口 |
| `DB_NAME` | ry-vue | 数据库名 |
| `DB_USERNAME` | root | MySQL 用户 |
| `DB_PASSWORD` | 123456 | MySQL 密码 |
| `DRUID_CONSOLE_ADMIN` | xingchen | Druid 监控账号 |
| `DRUID_CONSOLE_PWD` | 123456 | Druid 监控密码 |

---

## 七、常见问题排查

### Q1：后端启动报 `Communications link failure` / `Access denied`
数据库没启动或账密不对。确认 MySQL 在跑（`systemctl status mysql` / `sc query MySQL80`），
用命令行 `mysql -h localhost -u root -p` 实测账密，再核对 `application-druid.yml` 或环境变量。

### Q2：登录报「连接 Redis 失败」/ Token 校验异常
Redis 未启动或密码不对。`redis-cli ping` 应返回 PONG；有密码时在 `application.yml` 里配置 `spring.data.redis.password`。

### Q3：启动报 `Table 'ry-vue.sys_xxx' doesn't exist`
SQL 脚本没按第 2.2 节的**顺序**执行完整。`task.sql` / `redemption.sql` 依赖 `ry_20260321.sql` 先建好基础表。

### Q4：前端页面能打开但接口全部 404 / 代理错误
后端没起或端口不对。确认 8080 存活；Vite 代理目标在 `vite.config.js` 的 `baseUrl`，与后端端口保持一致。

### Q5：AI 助手提示「AI 服务未配置 API Key」
Key 尚未注入。确认 `application-local.yml` 存在且已填 Key，或环境变量 `ARK_API_KEY` 已在**启动后端的终端/服务**中生效。

### Q6：AI 无多模态/流式输出异常
检查部署在生产 Nginx 时是否设置了 `proxy_buffering off` 且 `proxy_read_timeout ≥ 300s`。

### Q7：Windows 启动.bat 闪退
脚本需要部分服务权限，尝试以管理员身份运行；并确认路径里没有中文空格导致的兼容问题。

### Q8：Maven 构建卡在下载依赖
配置国内镜像（阿里云 Maven）：

```xml
<!-- ~/.m2/settings.xml -->
<mirror>
  <id>aliyun</id>
  <mirrorOf>central</mirrorOf>
  <url>https://maven.aliyun.com/repository/public</url>
</mirror>
```

### Q9：npm install 慢或失败
```bash
npm config set registry https://registry.npmmirror.com
```

### Q10：中文乱码（Windows）
启动脚本均已 `chcp 65001`。如手工启动请配置 JVM `-Dfile.encoding=UTF-8`。

---

*文档维护：星辰健康管理系统项目组 ｜ 更新日期：2026-09-09*
