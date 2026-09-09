# 星辰企业管理系统（XingChen）v3.9.2

> 基于 Spring Boot 4.0 + Vue 3 前后端分离的企业综合管理平台，覆盖「组织权限 → 任务派发 → 积分激励 → 积分兑换 → AI 智能助手」的一体化企业管理闭环。

[![JDK](https://img.shields.io/badge/JDK-17-blue)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.3-brightgreen)](https://spring.io/projects/spring-boot)
[![Vue](https://img.shields.io/badge/Vue-3.5-42b883)](https://vuejs.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479a1)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis-6%2B-dc382d)](https://redis.io/)

---

## 一、项目概述

**星辰企业管理系统**是一套面向企业的综合性数字化管理解决方案，采用前后端分离架构，基于成熟的开源框架二次开发。系统围绕企业日常运营场景，提供账号权限管理、任务派发与验收、积分激励体系、积分商城与兑换审核、以及基于豆包（Doubao-Seed-2.0）大模型的多模态 AI 智能助手，帮助企业实现数字化、游戏化的高效管理。

面向对象为**管理员 / HR / 运营人员**，通过管理后台（`XingChen-Vue3`）完成全部管理工作：

| 模块 | 功能 |
|------|------|
| 系统管理 | 用户 / 角色 / 菜单 / 部门 / 岗位 / 字典 / 参数 / 通知公告 |
| 积分激励 | 积分余额管理、手动加减分、积分流水统计 |
| 积分商城 | 兑换订单审核（通过 / 驳回 / 退分） |
| 任务管理 | 任务派发 → 接受 → 完成 → 验收/驳回，任务申诉与提问回复 |
| AI 助手 | 多模态智能对话（文本 + 图片，SSE 流式输出） |
| 监控中心 | 在线用户、操作/登录日志、缓存、服务器、Druid 连接池监控 |

---

## 二、系统架构

```
┌─────────────────────────────────────────────────────────────┐
│                     客户端（浏览器）                          │
│                                                             │
│            管理后台前端  XingChen-Vue3                        │
│            Vue 3.5 + Element Plus + Vite 6 + Pinia           │
├─────────────────────────────────────────────────────────────┤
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
│   ├── sql/                   # 数据库初始化脚本
│   └── doc/                   # 环境使用手册（Word 版）
├── XingChen-Vue3/         # 管理后台前端（Vue3 + Element Plus + Vite 6）
├── docs/                  # 项目文档（部署文档、使用手册）
└── 一键启动.bat           # Windows 一键启动脚本（开发环境）
```

---

## 三、核心功能

### 任务管理
- **任务派发**：管理员派发任务 → 员工接受 → 提交完成结果 → 管理员验收（通过 / 驳回）
- **申诉与提问**：员工对任务发起申诉或提问，管理员回复处理

### 积分激励体系
- **积分管理**：员工积分余额查询、手动加减积分、积分流水明细（打卡 / 兑换 / 手动调整）
- **积分商城审核**：员工提交商品兑换申请，管理员审核通过或驳回（驳回自动退分）

### AI 智能助手
- 基于火山方舟（豆包 Doubao-Seed-2.0 Mini，OpenAI Responses 协议）
- 支持文本 + 图片多模态输入、SSE 流式输出
- 前端不接触 API Key，全部由后端统一代理

### 基础管理与安全
- RBAC 权限模型：用户 / 角色 / 菜单 / 部门 / 岗位，支持按钮级权限
- JWT Token 认证 + Spring Security 权限拦截
- Redis 会话缓存、登录防暴力破解（错误 5 次锁定 10 分钟）
- XSS 防护过滤、防盗链（可配置开关）
- MyBatis + PageHelper 分页、Druid 连接池监控、Quartz 定时任务
- 代码生成器一键生成 CRUD（xingchen-generator）

---

## 四、快速开始

> 详细的环境搭建与部署流程见 **[docs/DEPLOYMENT.md](docs/DEPLOYMENT.md)**（开发部署文档），
> 各模块操作指南见 **[docs/USER_GUIDE.md](docs/USER_GUIDE.md)**（使用手册）。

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
| 管理后台前端 | Vue 3.5 / Element Plus 2.13 / Vite 6 / Pinia 3 / ECharts | — |

---

## 七、文档导航

| 文档 | 说明 |
|------|------|
| [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md) | **开发部署文档**：环境搭建、数据库初始化、开发/生产部署全流程 |
| [docs/DEPLOYMENT-WINDOWS.md](docs/DEPLOYMENT-WINDOWS.md) | **Windows 部署文档**：从零开始的 Windows 详细部署步骤（含踩坑速查） |
| [docs/USER_GUIDE.md](docs/USER_GUIDE.md) | **使用手册**：管理后台各模块操作指南 |
| [XingChen-Vue/doc/星辰环境使用手册.docx](XingChen-Vue/doc/星辰环境使用手册.docx) | 环境使用手册（Word 版） |

---

## 八、版权与许可

本项目基于 [RuoYi-Vue](https://gitee.com/y_project/RuoYi-Vue) 二次开发，遵循其开源协议。项目代码仅供学习与大创项目展示使用。
