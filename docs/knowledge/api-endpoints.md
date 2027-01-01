# 前端 API 调用清单

> 生成时间：2027-01-01
> 封装基础：浏览器原生 `fetch`，由 `frontend/src/App.vue` 内部的 `api(url, options = {})` 封装
> 端点总数：15（动态订单操作按一个路径模式计）

## 封装层

| 文件 | 职责 |
|------|------|
| `frontend/src/App.vue` | 定义通用 `api` 请求函数，并在页面逻辑中调用全部 API；没有独立 API 模块 |
| `frontend/vite.config.js` | Vite 开发服务器将 `/api` 代理到 `http://localhost:8080`（同时代理 `/uploads`，不是 API 端点） |

## 请求封装与错误处理

- 每次调用使用 `fetch(url, { credentials: 'include', ...options })`，默认发送同源凭据；调用方提供的 `options` 可覆盖默认项。
- HTTP 204 返回 `null`；响应的 `Content-Type` 含 `application/json` 时解析 JSON，否则响应体记为 `null`。
- 非成功响应抛出 `Error`：优先使用 JSON `message`，否则使用 `请求失败（状态码）`。
- JSON 请求由调用方设置 `Content-Type: application/json` 并序列化请求体；商品表单创建/更新通过 `FormData` 发送，不手动指定 multipart 类型。
- 没有请求/响应拦截器、统一 token 注入、全局业务码处理、超时设置或取消请求逻辑。会话依赖 cookie（`credentials: include`）。
- 未使用 TypeScript；参数与响应类型没有静态声明，以下字段按可见调用代码概述。

## 端点清单

### 商品 `/api/v1/listings/*`

| 方法 | 路径 | 调用方 | 参数 | 响应 |
|------|------|--------|------|------|
| GET | `/api/v1/listings?{keyword,category,minPrice,maxPrice,page,size}` | `App.vue#loadListings` | 查询参数来自筛选状态；`page` 默认 1，`size` 为 12 | 使用 `result.list`, `result.page`, `result.pages`, `result.total`；其静态类型未声明 |
| POST | `/api/v1/listings` | `App.vue#saveProduct`（创建分支） | `FormData`: `product` JSON Blob（商品字段，`price` 转为 number）；最多 3 个 `images` 文件；`Idempotency-Key` 请求头 | 未读取返回值；响应类型未声明 |
| PUT | `/api/v1/listings/{productId}` | `App.vue#saveProduct`（编辑分支） | `FormData`: `product` JSON Blob；路径 ID 为 `editingId` | 未读取返回值；响应类型未声明 |
| DELETE | `/api/v1/listings/{productId}` | `App.vue#takeDown`（非管理员分支） | 路径 ID 为 `item.productId` | 未读取返回值；响应类型未声明 |

### 管理员商品 `/api/v1/admin/listings/*`

| 方法 | 路径 | 调用方 | 参数 | 响应 |
|------|------|--------|------|------|
| POST | `/api/v1/admin/listings/{productId}/takedown` | `App.vue#takeDown`（管理员分支） | 路径 ID 为 `item.productId` | 未读取返回值；响应类型未声明 |

### 用户与认证 `/api/v1/auth/*`, `/api/v1/users/*`, `/api/v1/admin/users/*`

| 方法 | 路径 | 调用方 | 参数 | 响应 |
|------|------|--------|------|------|
| POST | `/api/v1/auth/login` | `App.vue#submitAuth`（登录分支） | JSON `{ username, password, displayName, phone }`（序列化当前 `auth` 对象） | 用户对象赋给 `user`；字段类型未声明 |
| POST | `/api/v1/auth/register` | `App.vue#submitAuth`（注册分支） | JSON `{ username, password, displayName, phone }` | 用户对象赋给 `user`；字段类型未声明 |
| POST | `/api/v1/auth/logout` | `App.vue#signOut` | 无请求体 | 返回值忽略；可能为 204（封装支持）或其他成功响应 |
| GET | `/api/v1/users/me` | `App.vue#loadUser` | 无 | 用户对象赋给 `user`；字段类型未声明 |
| PUT | `/api/v1/users/me` | `App.vue#saveProfile` | JSON `{ displayName, phone }` | 用户对象赋给 `user`；字段类型未声明 |
| GET | `/api/v1/admin/users` | `App.vue#loadUsers` | 无 | 用户数组赋给 `users`；字段类型未声明 |
| PUT | `/api/v1/admin/users/{userId}/status` | `App.vue#toggleUser` | JSON `{ active: !item.active }`；路径 ID 为 `item.userId` | 未读取返回值；响应类型未声明 |

### 订单 `/api/v1/orders/*`

| 方法 | 路径 | 调用方 | 参数 | 响应 |
|------|------|--------|------|------|
| GET | `/api/v1/orders` | `App.vue#loadOrders` | 无 | 订单数组赋给 `orders`；字段类型未声明 |
| POST | `/api/v1/orders` | `App.vue#submitOrder` | JSON `{ contactName, contactPhone, note, productId }`；含 `Idempotency-Key` 请求头 | 返回值忽略；响应类型未声明 |
| POST | `/api/v1/orders/{orderId}/{action}` | `App.vue#updateOrder` | `orderId` 来自订单；`action` 为 `confirm`、`complete` 或 `cancel`。仅 cancel 发送 JSON `{ mutuallyAgreed }`（默认为 `false`，协商取消时传 `true`） | 返回值忽略；响应类型未声明 |

## 备注

- 前端源码中未发现独立 axios/HTTP 客户端实例或分模块 API 文件；API 请求集中在 `frontend/src/App.vue`。
- 端点路径未包含前端静态类型定义，因此具体响应 schema 均未声明。
