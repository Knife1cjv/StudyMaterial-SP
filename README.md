# 基于 Spring Boot + Vue 的 学习资料分享 管理系统

## 一、项目简介
随着在线学习资源的快速积累，学习者对资料检索、可信下载与社区互动提出了更高要求。本文围绕「学习资料分享平台」展开设计与实现说明，平台面向普通学习者、资料审核员与系统管理员三类角色，提供资料浏览与下载、积分激励、上传与审核、评论互动、举报处置、公告与通知、后台统计与配置等能力。系统采用 Spring Boot 2.7 构建 REST 风格后端，使用 Spring Security 与 JWT 实现身份认证与基于角色的访问控制；前端采用 Vue 3、Vite 与 Element Plus 实现响应式界面，通过 Axios 与后端 API 通信。

## 二、技术栈
- 后端：Spring Boot 3、MyBatis-Plus、MySQL 8、JWT、Swagger（Knife4j）
- 前端：Vue 3、Vite、Element Plus、Vue Router、Pinia、Axios、ECharts

## 三、环境要求
| 软件 | 版本 |
| --- | --- |
| JDK | 17 及以上 |
| Node.js | 18 及以上 |
| MySQL | 8.x |
| Maven | 3.8 及以上 |

## 四、快速开始
### 1. 初始化数据库

```sql
-- 创建数据库并执行脚本
CREATE DATABASE xxx_db DEFAULT CHARSET utf8mb4;
-- 然后执行 数据库/WebDev_第X组_数据库.sql
```

### 2. 启动后端

```bash
# 修改 application.yml 中的数据库地址、账号、密码
cd backend
mvn spring-boot:run
```

后端地址：http://localhost:8080　　接口文档：http://localhost:8080/doc.html

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端地址：http://localhost:5173　　测试账号：admin / 123456

## 五、项目结构
```
├── backend/    后端源码（Controller / Service / Mapper / Entity / Config）
├── frontend/   前端源码（api / router / store / views / components）
├── 数据库/     建表与初始数据脚本
└── 文档/       需求说明书、设计报告、接口文档等
```

## 六、常见问题
暂无




