# 账号与用户管理 API 文档

> 协议：HTTP REST；基础路径：`/api/v1`、`/api/v1/admin/users`
> 入口类：`AuthController`、`AdminUserController`
> 认证：使用 `HttpSession`。注册、登录无需既有会话；资料操作需登录；管理员用户操作需管理员角色。

| 路径 | 方法 | 功能 | 鉴权 |
|---|---|---|---|
| `/api/v1/auth/register` | POST | 注册普通用户 | 否 |
| `/api/v1/auth/login` | POST | 用户登录 | 否 |
| `/api/v1/auth/logout` | POST | 退出登录 | 会话 |
| `/api/v1/users/me` | GET | 查看当前用户资料 | 会话 |
| `/api/v1/users/me` | PUT | 修改当前用户资料 | 会话 |
| `/api/v1/admin/users` | GET | 查看用户列表 | 管理员 |
| `/api/v1/admin/users/{userId}/status` | PUT | 停用或恢复普通用户账号 | 管理员 |

## POST /api/v1/auth/register — 注册普通用户账号
**入口**：`AuthController.register`；成功状态 201。请求体 `RegisterRequest`：

| 字段 | 类型 | 必填 | 校验及说明 |
|---|---|---|---|
| username | String | 是 | `@NotBlank`, 长度 4–32, `[A-Za-z0-9_]+`；登录用户名 |
| password | String | 是 | `@NotBlank`, 长度 8–72；登录密码 |
| displayName | String | 是 | `@NotBlank`, 最多 40 字；展示昵称 |
| phone | String | 是 | `@NotBlank`, `1[3-9]\\d{9}`；中国大陆手机号 |

响应 `UserProfile`：`userId: String`（业务 ID，必填）、`username: String`（必填）、`displayName: String`（必填）、`phone: String`（联系电话，管理员可为空）、`role: String`（`USER`/`ADMIN`，必填）。注册成功建立会话。

## POST /api/v1/auth/login — 用户登录
**入口**：`AuthController.login`。请求体 `LoginRequest`：`username: String`（必填，`@NotBlank`，用户名）、`password: String`（必填，`@NotBlank`，密码）。响应字段同 `UserProfile`；成功建立会话。

## POST /api/v1/auth/logout — 退出登录
**入口**：`AuthController.logout`。无请求参数；使会话失效；成功状态 204 No Content，无响应体。

## GET /api/v1/users/me — 查看当前用户资料
**入口**：`AuthController.me`。无请求参数。响应 `UserProfile`：`userId: String`（必填，业务 ID）、`username: String`（必填，登录用户名）、`displayName: String`（必填，昵称）、`phone: String`（联系电话，管理员可为空）、`role: String`（必填，`USER` 或 `ADMIN`）。

## PUT /api/v1/users/me — 修改当前用户资料
**入口**：`AuthController.updateMe`。请求体 `UpdateProfileRequest`：`displayName: String`（必填，非空，最多 40 字）、`phone: String`（必填，非空，手机号正则 `1[3-9]\\d{9}`）。响应为上述 `UserProfile`。管理员资料由部署配置维护，业务逻辑拒绝修改。

## GET /api/v1/admin/users — 查看用户列表
**入口**：`AdminUserController.list`。无请求参数。响应 `Array<AdminUserView>`，每项：`userId: String`（必填，业务 ID）、`username: String`（必填，登录用户名）、`displayName: String`（必填，昵称）、`phone: String`（必填，联系电话）、`role: String`（必填，`USER`/`ADMIN`）、`active: boolean`（必填，账号是否启用）。

## PUT /api/v1/admin/users/{userId}/status — 停用或恢复普通用户账号
**入口**：`AdminUserController.setStatus`；Path `userId: String`（必填，目标用户业务 ID）。请求体 `SetAccountStatusRequest`：`active: boolean`（必填，是否启用）。成功状态 204，无响应体。

## 错误响应
`ApiError`：`code: String`（稳定错误代码，必填）、`message: String`（面向用户说明，必填）。参数校验错误代码为 `INVALID_ARGUMENT`。
