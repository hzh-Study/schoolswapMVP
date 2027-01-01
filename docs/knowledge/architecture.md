# 技术栈与架构全景

> 生成时间：2027-01-01
> 扫描依据：仓库根 README、`backend/pom.xml`、后端配置与源码结构、`frontend/package.json`。

## 1. 技术栈总览

| 维度 | 技术选型 | 版本 | 说明 |
| :--- | :--- | :--- | :--- |
| 后端语言 | Java | 21 | Maven `java.version`；README 要求 JDK 21 |
| 后端构建 | Maven | 未固定 | `backend/pom.xml`；未发现 Maven Wrapper |
| 后端框架 | Spring Boot | 4.2.0 | Maven parent 版本；使用 Spring MVC Web starter |
| HTTP API | Spring MVC | 由 Spring Boot 管理 | REST 控制器位于 `/api/v1`；请求参数使用 Jakarta Validation |
| 数据访问 | MyBatis Spring Boot Starter | 4.0.1 | XML mapper，开启下划线转驼峰映射 |
| 分页 | PageHelper | 6.1.1 | 通过 `PageInterceptor` 接入 MyBatis |
| 密码处理 | Spring Security Crypto | 由 Spring Boot 管理 | 使用 BCrypt；未发现 Spring Security Web 安全过滤链依赖 |
| API 文档 | springdoc OpenAPI UI | 3.2.1 | README 指向 `/swagger-ui.html` |
| 数据库 | MySQL | README 要求 8.0+ | 默认 local profile；JDBC 参数来自环境变量配置 |
| 连接池 | HikariCP | 由 Spring Boot 管理 | 配置最大连接 10、最小空闲 2、连接超时 3000ms |
| 测试数据库 | H2 | 版本由 Spring Boot 管理 | test profile 使用内存 H2，MySQL 兼容模式 |
| 后端测试 | Spring Boot Test | 由 Spring Boot 管理 | `backend/src/test` 有认证、商品、订单 API 测试 |
| 前端语言 | JavaScript | 未声明 | ES modules；`frontend/package.json` 未声明 `engines` |
| 前端框架 | Vue | `^3.5.48` | 版本范围来自 package manifest，未作为锁定安装版本 |
| 前端构建与开发服务器 | Vite | `^8.4.5` | Vue 插件 `@vitejs/plugin-vue` 为 `^6.1.2` |
| 浏览器测试工具 | Playwright | `^1.66.1` | npm script `test:browser` 调用 `scripts/browser-smoke.mjs` |
| Node.js / npm | Node.js 22.12+ / npm | README 要求 | Vite 8 环境要求见根 README；没有发现 `.nvmrc` 或 tool-versions |
| RPC / 消息队列 / 缓存 / 搜索 | 未发现 | - | 当前依赖与配置未见相关组件 |
| 监控 | 未发现 | - | 未见 Prometheus、Micrometer、Sentry 等显式配置 |

## 2. 架构设计

### 2.1 整体架构

这是一个前后端分离的校园二手交易 MVP。`frontend/` 是独立 Vue/Vite 应用，`backend/` 是单体 Spring Boot Maven 应用；没有证据表明后端拆为多模块或微服务。开发时 Vite 将 `/api` 和 `/uploads` 代理到后端 8080 端口。

后端提供注册登录、用户资料、商品发布/搜索、图片上传、订单流转和管理员操作 API。API 路径以 `/api/v1` 为前缀，使用 HTTP/JSON；商品发布包含 multipart 图片上传。应用端口可通过 `SERVER_PORT` 调整，默认 8080。

### 2.2 代码分层

后端按业务领域包组织，并在主要业务中采用 Controller → Service → Mapper 的分层：

- `auth/`：认证、用户资料与管理员用户管理；登录态通过 `HttpSession` 保存 `userId`。
- `listing/`：商品查询与维护、图片存储和上传资源配置。
- `orders/`：订单创建、查询及状态流转。
- `common/`：统一 API 异常处理、分页结果和分页配置。
- `resources/mapper/*.xml`：MyBatis SQL 映射；对应 Java Mapper 接口位于业务包内。

请求 DTO、领域数据行和响应视图类型也按业务包放置。当前结构是按业务域组织的经典分层，未见独立领域模型/应用/基础设施分层或 CQRS 模块。

前端清单表明应用使用 Vue 3 与 Vite；更细的前端模块边界以 `frontend/` 中的实现为准，本扫描任务授权读取范围不包含其余前端源码。

### 2.3 数据、中间件与服务间通信

默认配置连接本机 MySQL `schoolswap` 数据库，连接地址、用户名和密码分别可由 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD` 覆盖。数据源驱动为 MySQL Connector/J，连接池为 HikariCP。默认 SQL 初始化关闭；仓库包含 MySQL schema 与 H2 测试 schema。test profile 使用 H2 内存数据库，并将 SQL 初始化指向 `db/schema-h2.sql`。

上传目录由 `SCHOOLSWAP_UPLOAD_DIR` 覆盖，默认 `./uploads`。预置管理员用户名和密码由 `SCHOOLSWAP_ADMIN_USERNAME`、`SCHOOLSWAP_ADMIN_PASSWORD` 提供，密码未在仓库内设置固定值。默认 profile 为 `local`。

未发现 Redis、消息队列、独立搜索引擎、RPC 客户端或服务发现配置；应用内模块通过 Java 注入调用服务与 Mapper，没有已识别的跨服务通信场景。

## 3. 工程规范

| 规范项 | 工具 / 配置 | 说明 |
| :--- | :--- | :--- |
| 后端构建 | Maven，`backend/pom.xml` | Spring Boot Maven 插件；未发现 Maven Wrapper |
| 前端构建 | npm scripts，`frontend/package.json` | `dev`、`build`、`preview` 与 `test:browser` |
| CI/CD | 未发现配置 | 扫描范围内未见 `.github/workflows` 或根级 CI 配置 |
| 代码规范 | 未发现专用配置 | 未见 Checkstyle/ESLint 等配置证据 |
| 容器化 | 未发现配置 | 未见 Dockerfile 或 compose 文件 |
| 后端自动化测试 | `backend/src/test` | 有认证、商品和订单 API 测试；未见覆盖率插件配置 |
| 浏览器冒烟 | Playwright | 由前端 `test:browser` 脚本启动 |
| OpenAPI | springdoc | 服务启动后 README 指向 `/swagger-ui.html` |

## 4. 待确认项

- Maven、Node.js 和依赖的实际解析版本取决于运行环境与依赖解析结果；文档记录构建声明或 README 要求，不推断运行时实际版本。
- CI/CD、代码风格检查、容器化和测试覆盖率门槛目前没有仓库配置证据。

<!-- helix:frontend-architecture:start -->
## 前端技术栈总览

| 维度 | 技术选型 | 版本 | 说明 |
| :--- | :--- | :--- | :--- |
| 语言 | JavaScript | 未声明 | ES modules；未发现 TypeScript 配置 |
| 框架 | Vue | `^3.5.48` | 单文件组件，入口为 `src/main.js` |
| 构建工具 | Vite | `^8.4.5` | 使用 `@vitejs/plugin-vue` `^6.1.2` |
| 包管理器 | npm | 未固定 | 存在 `package-lock.json` |
| 状态管理 | Vue 响应式 API | Vue 依赖版本 | 使用 `ref`、`reactive`、`computed`；未发现独立状态管理依赖 |
| 样式 | 原生 CSS | - | `src/style.css` 与 `src/order.css`；未发现 CSS 框架或预处理器依赖 |
| 浏览器测试 | Playwright | `^1.66.1` | `test:browser` 脚本执行 `scripts/browser-smoke.mjs` |
| 代码规范 | 未发现 | - | 未发现 ESLint 或 Prettier 依赖/配置 |

<!-- helix:frontend-architecture:end -->