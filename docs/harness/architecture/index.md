# 架构约束

## 已确认的系统边界

- 当前是前后端分离部署形态：`frontend/` 为 Vue 3/Vite 应用，`backend/` 为 Java 21/Spring Boot 4.2.0 单体应用。开发代理将 `/api` 与 `/uploads` 指向后端默认 8080 端口。
- 后端按 `auth/`、`listing/`、`orders/`、`common/` 业务包分组，主要业务采用 Controller → Service → Mapper；MyBatis XML 位于资源 mapper 目录。
- 前端经 HTTP/JSON 调用 `/api/v1`；未扫描到 RPC、消息队列、服务发现或外部业务服务。
- 数据库为单一默认数据源，默认 MySQL，测试 profile 使用 H2。没有多数据源或读写分离证据。
- 服务边界为账号、商品、图片引用和订单交易；支付、自动履约及异步业务事件不在当前已扫描能力中。

## 技术版本事实

Java 21、Spring Boot 4.2.0、MyBatis Spring Boot Starter 4.0.1、Vue `^3.5.48`、Vite `^8.4.5`。版本事实来自扫描，不表示必须永久固定；具体版本变更应在规格中评估兼容影响。

## 规范性来源

以上条目是当前已确认的基线结构与评审边界，依据用户项目目标和 Init 扫描结果整理。实现细节、业务规则和 API 当前行为以 knowledge 为准，不作为不可变要求。
