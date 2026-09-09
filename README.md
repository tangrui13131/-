# 星辰健康管理系统（XingChen）v3.9.2

> 基于 Spring Boot 4.0 + Vue 3 前后端分离的企业级员工健康管理平台，融合「健康打卡 → 积分激励 → 积分兑换 → AI 智能分析」的数字化健康管理闭环。

[![JDK](https://img.shields.io/badge/JDK-17-blue)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.3-brightgreen)](https://spring.io/projects/spring-boot)
[![Vue](https://img.shields.io/badge/Vue-3.5-42b883)](https://vuejs.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479a1)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis-6%2B-dc382d)](https://redis.io/)

---

## 一、项目概述

**星辰健康管理系统**是一套面向企业的健康管理数字化解决方案，采用前后端分离架构。系统以「员工健康」为核心，通过游戏化的健康打卡获取积分、积分兑换健康商品、任务派发与申诉管理，并集成基于豆包（Doubao-Seed-2.0）大模型的多模态 AI 健康助手，为健康管理注入智能化能力。

系统提供两大入口：

| 入口 | 面向对象 | 核心功能 |
|------|---------|---------|
| **管理后台**（`XingChen-Vue3`） | 管理员 / HR | 用户与权限管理、健康积分管理、积分兑换审核、任务派发与验收、申诉处理、监控统计 |
| **用户前台**（`xingchen-ui-user`） | 普通员工 | 每日健康打卡、AI 健康助手、健康数据总览、积分商城、个人中心 |

---

## 二、系统架构

```
┌─────────────────────────────────────────────────────────────┐
│                     客户端（浏览器）                          │
├──────────────────┬──────────────────────────────────────────┤
│   管理后台前端     │            用户前台前端                   │
│  XingChen-Vue3   │      xingchen-ui-user                    │
│  Vue3+ElementPlus│      Vue3+ElementPlus(轻量)               │
│  Vite 6 + Pinia  │      Vite 5 + Pinia                      │
├──────────────────┴──────────────────────────────────────────┤
│              Nginx / Vite Dev Proxy（代理层）                 │
├─────────────────────────────────────────────────────────────┤
│                  Spring Boot 4.0 后端                        │
│  admin(Controller入口) / framework(安全+拦截) / system(业务)  │
│  quartz(定时任务) / generator(代码生成) / common(通用工具)     │
├──────────────────────────┬──────────────────────────────────┤
│      MySQL 8.x           │           Redis                  │
│    (Druid 连接池)         │   (Token / 缓存 / 会话 / 限流)    │
└──────────────────────────┴──────────────────────────────────┘
                          │
              火山方舟 Ark（豆包大模型，SSE 流式）
```

**仓库目录结构：**

```
├── XingChen-Vue/          # 后端 Spring Boot（Maven 多模块）
│   ├── xingchen-admin/        # 启动模块 + Controller 入口 + 配置文件
│   ├── xingchen-framework/    # 安全配置、拦截器、过滤器
│   ├── xingchen-system/       # 系统业务模块（用户/角色/积分/任务等）
│   ├── xingchen-quartz/       # 定时任务模块
│   ├── xingchen-generator/    # 代码生成模块
│   ├── xingchen-common/       # 通用工具类、常量、异常
│   └── sql/                   # 数据库初始化脚本
├── XingChen-Vue3/         # 管理后台前端（Vue3 + Element Plus + Vite 6）
├── xingchen-ui-user/      # 用户前台前端（Vue3 + Element Plus + Vite 5）
├── docs/                  # 项目文档（部署文档、使用手册）
├── 安装说明.txt           # 快速安装指引
└── 一键启动.bat           # Windows 一键启动脚本（开发环境）
```

---

## 三、核心功能

### 管理后台（面向管理员 / HR）
- **系统管理**：用户、角色、菜单、部门、岗位、字典、参数、通知公告
- **积分管理**：员工积分余额查询、HR 手动加减积分、积分流水明细
- **兑换审核**：积分兑换订单审核（通过 / 驳回）
- **任务派发**：HR 派发任务 → 员工接受 → 提交完成结果 → HR 验收（通过 / 驳回）
- **申诉处理**：员工对任务的申诉与提问，HR 回复
- **监控中心**：在线用户、操作日志、登录日志、缓存监控、服务器监控、Druid 连接池监控
- **AI 助手**：多模态 AI 对话（支持文本 + 图片）

### 用户前台（面向普通员工）
- **每日健康打卡**：睡眠、饮水、运动、久坐等多维度打卡，获取积分奖励（含连续打卡奖励）
- **AI 健康助手**：与豆包大模型对话，支持上传图片的多模态健康咨询（SSE 流式输出）
- **健康数据总览**：健康评分雷达图、趋势曲线
- **积分商城**：浏览可兑换商品、提交兑换申请、查看兑换结果
- **个人中心**：资料修改、密码修改、积分明细

### 关键技术特性
- JWT Token 认证 + Spring Security 权限拦截（RBAC 权限模型）
- Redis 会话缓存、登录防暴力破解（错误 5 次锁定 10 分钟）
- XSS 防护过滤、表单/接口防盗链（可配置开关）
- AI 请求由后端统一代理（前端不接触 API Key），支持 SSE 流式响应
- MyBatis + PageHelper 分页、Druid 连接池监控、Quartz 定时任务
- 代码生成器一键生成 CRUD（xingchen-generator）

---

## 四、快速开始

> 详细的环境搭建与部署流程见 **[docs/DEPLOYMENT.md](docs/DEPLOYMENT.md)**（开发部署文档），
> 各端操作指南见 **[docs/USER_GUIDE.md](docs/USER_GUIDE.md)**（使用手册）。

### 环境要求

- JDK 17+、Node.js 18+、Maven 3.8+、MySQL 8.0+、Redis 6.0+

### 三分钟启动（开发环境）

```bash
# 1. 克隆仓库
git clone https://github.com/tangrui13131/tea-dachuang.git
cd tea-dachuang

# 2. 初始化数据库：导入 XingChen-Vue/sql/ 下的全部 SQL
#    （依次执行 ry_20260321.sql → points_log.sql → redemption.sql → task.sql → quartz.sql）

# 3. 修改后端配置（XingChen-Vue/xingchen-admin/src/main/resources/）：
#    - application-druid.yml：数据库连接（已支持环境变量 DB_PASSWORD 等覆盖）
#    - 复制 application-local.yml.example 为 application-local.yml 填入 AI Key（可选）

# 4. 启动后端（端口 8080）
cd XingChen-Vue && mvn clean package -DskipTests
java -jar xingchen-admin/target/xingchen-admin.jar

# 5. 启动管理后台前端（端口 5173）
cd XingChen-Vue3 && npm install && npm run dev

# 6. 启动用户前台前端（端口 81）
cd xingchen-ui-user && npm install && npm run dev
```

**默认管理员账号：** `admin` / `admin123`（首次登录后请立即修改密码）

---

## 五、安全说明

本仓库已做以下安全处理，**请勿在仓库中提交任何真实密钥**：

- AI 火山方舟 API Key 通过环境变量 `ARK_API_KEY` 或不入库的 `application-local.yml` 注入（模板见 `application-local.yml.example`）
- 数据库地址 / 账号 / 密码支持环境变量覆盖：`DB_HOST`、`DB_PORT`、`DB_NAME`、`DB_USERNAME`、`DB_PASSWORD`
- Druid 控制台账号支持环境变量覆盖：`DRUID_CONSOLE_ADMIN`、`DRUID_CONSOLE_PWD`
- `node_modules/`、`dist/`、`target/`、`application-local.yml` 等均已加入 `.gitignore`

---

## 六、技术栈明细

| 层级 | 技术 | 版本 |
|------|------|------|
| 后端框架 | Spring Boot | 4.0.3 |
| 认证安全 | Spring Security + JWT | — |
| ORM | MyBatis + PageHelper | — |
| 数据库 / 缓存 | MySQL 8.0 / Redis 6+ | Druid 连接池 |
| 定时任务 | Quartz | — |
| AI 大模型 | 火山方舟 Ark（豆包 Doubao-Seed-2.0 Mini，OpenAI Responses 协议） | — |
| 管理后台前端 | Vue 3.5 / Element Plus 2.13 / Vite 6 / Pinia 3 | — |
| 用户前台前端 | Vue 3.3 / Element Plus 2.4 / Vite 5 / Pinia 2 | — |

---

## 七、文档导航

| 文档 | 说明 |
|------|------|
| [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md) | **开发部署文档**：环境搭建、数据库初始化、开发/生产部署全流程 |
| [docs/USER_GUIDE.md](docs/USER_GUIDE.md) | **使用手册**：管理后台与用户前台各模块操作指南 |
| [安装说明.txt](安装说明.txt) | 快速安装指引（历史版本） |
| [XingChen-Vue/doc/星辰环境使用手册.docx](XingChen-Vue/doc/星辰环境使用手册.docx) | 环境使用手册（Word 版） |

---

## 八、版权与许可

本项目基于 [RuoYi-Vue](https://gitee.com/y_project/RuoYi-Vue) 二次开发，遵循其开源协议。项目代码仅供学习与大创项目展示使用。
