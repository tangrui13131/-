# 星辰企业管理系统 — Windows 部署文档

> 适用版本：v3.9.2 ｜ 适用系统：Windows 10 / 11、Windows Server
> 从零开始，在本机把整套系统跑起来（MySQL + Redis + 后端 + 管理后台前端）
> 预计耗时：首次约 40–60 分钟（大头是软件下载与 Maven 依赖）

---

## 目录

1. [你要装什么（总览）](#一你要装什么总览)
2. [安装基础环境](#二安装基础环境)
3. [安装 MySQL](#三安装-mysql)
4. [安装 Redis](#四安装-redis)
5. [初始化数据库](#五初始化数据库)
6. [后端配置与启动](#六后端配置与启动)
7. [前端启动](#七前端启动)
8. [一键启动（可选）](#八一键启动可选)
9. [部署验证清单](#九部署验证清单)
10. [踩坑速查](#十踩坑速查)

---

## 一、你要装什么（总览）

| 软件 | 版本要求 | 是否必装 | 用途 |
|------|---------|---------|------|
| JDK | **17+**（必须） | ✅ | 后端运行 |
| Node.js | 18+（推荐 20 LTS） | ✅ | 前端开发服务 |
| Maven | 3.8+ | ✅ | 后端构建 |
| MySQL | 8.0+ | ✅ | 主数据库 |
| Redis | 6.0+ 兼容 | ✅ | Token / 缓存（系统强依赖，不装起不来） |
| Git | 任意 | ⬜ | 取代码（可以直接下载 zip 代替） |

**下载快捷方式（国内建议用国内镜像/官网均可）：**

- JDK 17：https://adoptium.net/temurin/releases/?version=17 （选 Windows x64 .msi）
- Node.js：https://nodejs.org/ （选 LTS）
- Maven：https://maven.apache.org/download.cgi
- MySQL 8：https://dev.mysql.com/downloads/installer/
- Redis（Windows 兼容版）：https://github.com/tporadowski/redis/releases

---

## 二、安装基础环境

### 2.1 安装 JDK 17

1. 运行 JDK 的 .msi 安装包一路下一步（默认装在 `C:\Program Files\Eclipse Adoptium\jdk-17...`）
2. 配置环境变量（安装包一般会自动配置；如没有则手动）：
   - 系统变量新建 `JAVA_HOME` = JDK 安装目录
   - `Path` 里确保有 `%JAVA_HOME%\bin`
3. 验证：打开**新的** PowerShell：

```powershell
java -version
# 应显示 openjdk version "17.x"
```

> ⚠️ 注意：**不要只用 JDK 8**，Spring Boot 4.0 要求 17+，低了会直接编译失败。

### 2.2 安装 Node.js

一路下一步，装完验证：

```powershell
node -v   # 应 ≥ v18
npm -v
```

### 2.3 安装 Maven

1. 解压下载的 `apache-maven-3.9.x-bin.zip` 到如 `D:\maven`
2. 环境变量：
   - 新建 `MAVEN_HOME` = `D:\maven\apache-maven-3.9.x`
   - `Path` 追加 `%MAVEN_HOME%\bin`
3. 验证：

```powershell
mvn -v   # 应显示 Maven 3.8+ 与 java 17
```

4. **（强烈建议）配置国内镜像**，否则第一次构建要下很久：
   编辑 `%USERPROFILE%\.m2\settings.xml`（没有就新建），写入：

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

5. （可选）npm 也配国内镜像，加速前端依赖：

```powershell
npm config set registry https://registry.npmmirror.com
```

---

## 三、安装 MySQL

1. 下载 MySQL Installer，安装时选 **Server only**（或自定义只装 Server）
2. 记住你设置的 root 密码（下文用 `你的MySQL密码` 占位；本地测试用 `123456` 最省事，因为后端默认值就是它）
3. 验证（PowerShell，如 mysql 不在 PATH 就用完整路径 `C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe`）：

```powershell
mysql -u root -p
# 输入密码进入即成功；exit 退出
```

4. 确认 Windows 服务在跑（服务名一般叫 `MySQL80`）：

```powershell
sc query MySQL80
# STATE 应为 RUNNING；没跑就：net start MySQL80
```

---

## 四、安装 Redis

Windows 不提供官方 Redis，用兼容实现最简单。

### 方式 A：tporadowski/redis（免安装，最简单）

1. 到 https://github.com/tporadowski/redis/releases 下载 `Redis-x64-5.x.x.zip`
2. 解压到 `D:\Redis`
3. 启动（可以不做服务，开发够用）：

```powershell
D:\Redis\redis-server.exe
# 保持窗口开着；看到 READY 标志即成功
```

4. 新开一个窗口验证：

```powershell
D:\Redis\redis-cli.exe ping
# 返回 PONG 即成功
```

### 方式 B：Memurai（作为 Windows 服务运行）

到 https://www.memurai.com/ 下载安装，装完自动注册为服务，随 Windows 自启，验证同样是 `redis-cli ping`。

> ⚠️ Redis 是系统**强依赖**（登录 Token、验证码、限流都存里面），不装后端会启动报错。

---

## 五、初始化数据库

### 5.1 创建数据库

数据库名必须是 `ry-vue`（后端默认名）。登录 MySQL 后执行：

```sql
CREATE DATABASE `ry-vue` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

### 5.2 按顺序导入脚本（顺序不能乱！）

脚本在仓库的 `XingChen-Vue\sql\` 目录，共 5 个，按此顺序导入：

| 顺序 | 文件 | 内容 |
|------|------|------|
| 1 | `ry_20260321.sql` | 核心表 + 初始数据 |
| 2 | `points_log.sql` | 积分流水表 |
| 3 | `redemption.sql` | 兑换订单表（依赖脚本 1、2） |
| 4 | `task.sql` | 任务/申诉表 |
| 5 | `quartz.sql` | 定时任务表 |

**方式 A：图形化工具（推荐新手）**

用 Navicat / DBeaver / DataGrip 连上后，打开 `ry-vue` 库，**依次**执行上面 5 个文件（工具里一般叫「运行 SQL 文件」，运行完再运行下一个）。

**方式 B：命令行**

```powershell
cd 路径\到\项目\XingChen-Vue\sql

mysql -u root -p ry-vue < ry_20260321.sql
mysql -u root -p ry-vue < points_log.sql
mysql -u root -p ry-vue < redemption.sql
mysql -u root -p ry-vue < task.sql
mysql -u root -p ry-vue < quartz.sql
```

### 5.3 验证

```sql
USE `ry-vue`;
SHOW TABLES;
-- 应看到几十张 sys_ 开头的表，包括 sys_user、sys_points_log、sys_task

SELECT user_id, user_name, points FROM sys_user;
-- admin 和 ry 两个账号，初始积分 500
```

---

## 六、后端配置与启动

### 6.1 配置文件在哪

```
XingChen-Vue\xingchen-admin\src\main\resources\
├── application.yml              # 主配置（端口 8080、Redis、Token 等）
├── application-druid.yml        # 数据库连接配置
└── application-local.yml.example # AI 密钥模板（可选）
```

### 6.2 数据库配置（application-druid.yml）

```yaml
spring:
    datasource:
        druid:
            master:
                url: jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:ry-vue}?...
                username: ${DB_USERNAME:root}
                password: ${DB_PASSWORD:123456}
```

- **本地 MySQL root 密码就是 123456 → 什么都不用改**，直接用
- **密码不是 123456 → 两种改法选一**：
  - 改这个文件里 `${DB_PASSWORD:123456}` 的默认值（自己的地盘怎么改都行）
  - 或设置系统环境变量 `DB_PASSWORD`（推荐，配置文件保持干净）

### 6.3 AI 助手（可选，不配不影响其他功能）

配置方式（二选一）：

**方式 A：环境变量（推荐）** —— 系统属性 → 高级 → 环境变量 → 新建用户变量：

| 变量 | 值 |
|------|-----|
| `ARK_API_KEY` | 你的火山方舟 Key（形如 ark-xxxx-...） |
| `ARK_MODEL` | （可选）doubao-seed-2-0-mini-260215 |

**方式 B：本地配置文件** —— 把 `application-local.yml.example` 复制一份改名 `application-local.yml`，填入：

```yaml
ai:
  ark:
    api-key: ark-你的真实Key
```

没有 Key 时系统照常启动，只是 AI 对话会返回提示"请配置 API Key"。

### 6.4 后端构建与启动

```powershell
cd 路径\到\项目\XingChen-Vue

# 构建（首次要下载大量依赖，配合阿里云镜像约 3–10 分钟）
mvn clean package -DskipTests

# 看到 BUILD SUCCESS 后，启动
java -jar xingchen-admin\target\xingchen-admin.jar
```

启动成功标志：控制台打出 ASCII 艺术字启动横幅，无 ERROR。

验证：

```powershell
curl http://localhost:8080/captchaImage
# 返回 JSON（含 img 字段）即正常
```

> 这是**先打包后运行**的方式。日常开发也可以 `mvn spring-boot:run -pl xingchen-admin`。

### 6.5 后端端口与地址

| 服务 | 端口/地址 |
|------|----------|
| 后端 API | http://localhost:8080 |
| Druid 监控 | http://localhost:8080/druid （账号 `xingchen` / `123456`） |

---

## 七、前端启动

管理后台前端在本项目根的 `XingChen-Vue3\` 目录：

```powershell
cd 路径\到\项目\XingChen-Vue3

npm install        # 首次安装，几分钟
npm run dev        # 启动开发服务
```

启动后浏览器自动打开（或被提示访问）：**http://localhost:5173**

登录：

| 账号 | 密码 | 角色 |
|------|------|------|
| admin | admin123 | 超级管理员 |

首次登录后请改密码！Vite 代理已自动把 `/dev-api` 转发到 `http://localhost:8080`，**不用改跨域**。

---

## 八、一键启动（可选）

仓库根目录的 `一键启动.bat` 让 Windows 更省事：

- 自动检查并拉起 MySQL 服务（需管理员权限运行）
- 自动检查并拉起 Redis
- 自动启动后端（需要有 Maven 时用 `mvn spring-boot:run`）

**使用**：右键 -> 「以管理员身份运行」。但一般还是推荐用第六、七节中的手动方式启动，更可控。

---

## 九、部署验证清单

把这些都打勾，说明部署完成：

- [ ] `java -version` 显示 17+；`node -v` ≥ 18；`mvn -v` 正常
- [ ] `sc query MySQL80` RUNNING；`redis-cli ping` 返回 PONG
- [ ] 数据库 `ry-vue` 已建好，`SHOW TABLES` 能看到 `sys_user` 等表
- [ ] `curl http://localhost:8080/captchaImage` 返回 JSON
- [ ] 后端启动日志无 ERROR
- [ ] http://localhost:5173 能打开登录页
- [ ] admin / admin123 登录成功，进入后台
- [ ] 任务、积分、AI 助手等各菜单能正常打开

---

## 十、踩坑速查

### 1) 后端报「Table ... doesn't exist」
SQL 没**按顺序**导完。`redemption.sql`、`task.sql` 依赖前面建的表，删库重来按第五章顺序导一遍。

### 2) 后端报 `Communications link failure` / `Access denied`
MySQL 没启动或密码不对。确认 `sc query MySQL80` 是 RUNNING，密码和 `application-druid.yml` 里的一致。

### 3) 启动报 Redis 连接失败 / Token 相关异常
Redis 没跑。开个窗口执行 `D:\Redis\redis-server.exe`，或装 Memurai 作服务。

### 4) 前端能开、接口全部 404
后端没起，或 8080 不通。先看后端窗口里的报错；Vite 代理目标写死在 `XingChen-Vue3/vite.config.js` 的 `baseUrl`，需跟后端端口一致。

### 5) 登录报「验证码已失效」
验证码 2 分钟过期，刷新验证码重新输入；多次失败可能触发 10 分钟锁。

### 6) mvn 卡在下载依赖
没配阿里云镜像，见 2.3；或者干脆把 Maven 换成 IDEA 自带的 Maven + 默认镜像换阿里云。

### 7) npm install 失败
```powershell
# 清缓存重试
npm cache clean --force
Remove-Item -Recurse -Force node_modules,package-lock.json
npm install
# 还失败就切换镜像
npm config set registry https://registry.npmmirror.com
```

### 8) 启动.bat 闪退
用「以管理员身份运行」；路径里尽量避免中文和空格。

### 9) 中文乱码
后端启动时加参数：`java -Dfile.encoding=UTF-8 -jar xxx.jar`（脚本里常用 chcp 65001）。

### 10) 8080 / 5173 端口被占
```powershell
netstat -ano | findstr :8080   # 看占用进程 PID
tasklist | findstr <PID>
# 换端口：application.yml 的 server.port / vite.config.js 的 server.port
```

### 11) AI 助手提示未配置 Key
环境变量 `ARK_API_KEY` 要设置在**启动后端的环境**里（本机：用户变量+重新启动终端），
或确认 `application-local.yml` 确实存在且文件名没写成 `.yml.example`。

### 12) 生产化之前的检查（部署到真实服务器时）
- `token.secret` 换成 24 位+随机串
- Druid 默认密码改掉（或关闭监控页）
- MySQL 密码改强密码
- 打开防火墙只放 80/443/对应端口
- 用 HTTPS（可以用 nginx + Let's Encrypt）

---

## 附：一页速查（CLI 备注）

```powershell
# 环境检查
java -version; node -v; mvn -v

# 服务检查
sc query MySQL80
D:\Redis\redis-cli.exe ping

# 数据库（登录后）
# CREATE DATABASE `ry-vue` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
# USE ry-vue; SHOW TABLES;

# 后端
cd XingChen-Vue
mvn clean package -DskipTests
java -jar xingchen-admin\target\xingchen-admin.jar

# 前端
cd XingChen-Vue3
npm install
npm run dev

# 登录：http://localhost:5173   admin / admin123
```

---

*文档维护：星辰企业管理系统项目组 ｜ 更新日期：2026-09-09*
