# 项目约束

本仓库是 brownfield 校园二手交易系统。扫描到的实现是现状证据，不因其存在而自动成为不可变约束；硬约束需来自用户确认或适用规约。

## 已确认范围与来源

- 产品目标：校园二手交易，覆盖商品发布、浏览、搜索、下单和用户管理。来源：用户确认的项目目标。
- 毕业设计文档计划覆盖需求分析、数据库设计和系统测试。来源：用户提供的项目说明。
- 技术与系统现状：Java 21 / Spring Boot 4.2.0 后端、Vue 3 / Vite 前端、MySQL 数据库；来源：顶层 Init 扫描知识，见 `docs/knowledge/architecture.md`。
- 尚无已确认的跨需求业务不变量；当前业务行为见 `docs/knowledge/domain-model.md`，不能单凭现状升级为硬规则。

## 约束索引

| 文件/目录 | 定位 | 加载时机 |
|---|---|---|
| [invariants/biz.md](invariants/biz.md) | 已确认业务不变量及待确认边界 | 涉及账号、商品或订单规则时 |
| [architecture/index.md](architecture/index.md) | 应用分层、边界、数据源和依赖约束 | 涉及系统结构或技术依赖时 |
| [infrastructure/api.md](infrastructure/api.md) | REST 协议、认证与接口变更 | 涉及 HTTP API 或错误处理时 |
| [infrastructure/concurrency.md](infrastructure/concurrency.md) | 事务、并发写与异步能力 | 涉及状态更新或并发时 |
| [infrastructure/database.md](infrastructure/database.md) | MySQL/H2、MyBatis、模型与迁移 | 涉及数据模型或 SQL 时 |
| [infrastructure/index.md](infrastructure/index.md) | 基础设施文件目录 | 选择 API、并发、数据库、安全或日志约束时 |
| [infrastructure/logging.md](infrastructure/logging.md) | 日志能力与观测策略待确认项 | 涉及异常、日志或追踪时 |
| [infrastructure/security.md](infrastructure/security.md) | 会话认证、权限与敏感配置 | 涉及身份、权限或凭据时 |
| [linters/index.md](linters/index.md) | 代码及规格证据检查入口 | 修改实现或规格证据时 |
| [linters/invariant-check.py](linters/invariant-check.py) | 检查已确认业务不变量 | 修改业务逻辑或不变量时 |
| [linters/spec-sync-check.py](linters/spec-sync-check.py) | warning-only 规格与证据同步提醒 | 修改代码或规格证据时 |

## 全局约束摘要

- 评审必须区分扫描记录的当前行为与已确认的规范性约束。
- 不得把尚未确认的业务规则作为跨需求不变量。
- 系统职责限于当前已确认的校园交易目标；新增范围须由需求规格确认。
- 需求实现与验证须保留对应规格、任务及真实验证证据。

## 前端约束摘要与索引

- 项目为 brownfield，评审以现有系统兼容性、影响范围和迁移成本为主。
- Vue 3/Vite 前端当前采用 JavaScript；目录、组件和 API 组织方式是现状证据，不自动构成永久约束。
- 当前没有已确认的跨需求业务不变量；具体业务规则由需求规格明确。
- 全栈 API 与开发代理变更需检查前后端兼容。

| 文件/目录 | 定位 | 加载时机 |
|---|---|---|
| [architecture/layering.md](architecture/layering.md) | 前端分层现状与边界评审 | 涉及前端模块或目录调整时 |
| [infrastructure/build.md](infrastructure/build.md) | npm/Vite 构建与代理现状 | 涉及构建或联调时 |
| [infrastructure/types.md](infrastructure/types.md) | JavaScript/类型配置现状 | 涉及类型系统或迁移时 |
| [infrastructure/lint.md](infrastructure/lint.md) | lint/format 配置现状 | 涉及代码质量工具时 |
| [invariants/component.md](invariants/component.md) | Vue 组件现状与评审项 | 涉及组件时 |
| [invariants/state.md](invariants/state.md) | Vue 本地状态现状与评审项 | 涉及状态或数据流时 |
| [invariants/api.md](invariants/api.md) | fetch 封装与接口兼容评审 | 涉及 API 调用时 |

前端事实来源：`docs/knowledge/architecture.md`、`build.md`、`structure.md`、`components.md`、`state.md`、`api-endpoints.md`。扫描到的行为不能单独升级为不可变约束；本次增量保留原有后端约束内容。
