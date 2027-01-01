# 项目上下文

- **project-mode**: brownfield
- **业务域**: 校园二手交易
- **架构风格**: Vue/Vite 前端与 Spring Boot 单体后端分离，通过 HTTP/JSON 交互；后端按业务域包和 Controller → Service → Mapper 分层，MyBatis XML 访问单一默认数据源。
- **技术栈**: Java 21 / Spring Boot 4.2.0 / Spring MVC / MyBatis 4.0.1 / MySQL 8.0+（测试使用 H2）/ Vue 3.5 / Vite 8。
- **判定依据**:
  - brownfield: 当前仓库已有后端、前端及数据库/API/领域扫描产物，技术方案按兼容演进设计评审。
  - 事实基于 2027-01-01 顶层 `/helix:init` 全栈扫描结果；细节见本索引列出的架构、数据库、API、领域与前端知识文件。

## 项目目标

建设校园二手交易平台，支持商品发布、浏览、搜索、下单和用户管理。毕业设计文档计划覆盖需求分析、数据库设计和系统测试。

## 当前系统概况

后端是 Java 21、Spring Boot 4.2.0、Spring MVC 与 MyBatis 的 Maven 单体应用，使用 MySQL；测试配置使用内存 H2。前端使用 Vue 3 与 Vite，通过 `/api`、`/uploads` 开发代理连接后端。当前能力包括账号管理、商品发布与发现、图片引用及订单状态操作；没有扫描到外部业务服务、消息队列、Redis 或独立搜索服务。

## 运行与验证入口

- 后端：`cd backend; mvn spring-boot:run`；测试：`cd backend; mvn test`。
- 前端：`cd frontend; npm run dev`；构建：`cd frontend; npm run build`；浏览器冒烟：`cd frontend; npm run test:browser`。
- 仓库根 README 另记录本地 MySQL 启动脚本 `scripts/start-local-mysql.ps1`。

## 评审依据

评审以现有系统兼容性、影响范围、迁移成本为主。扫描描述的是当前行为，不自动构成跨需求硬约束；已确认的规范约束见 `docs/harness/`。

## 待确认

- 当前没有已确认的跨需求业务不变量；具体需求应由后续规格确认。
- 生产部署、统一身份认证与生产级运维策略未纳入现有已确认范围。
