# 订单 API 文档

> 协议：HTTP REST；基础路径：`/api/v1/orders`
> 入口类：`OrderController`
> 认证：全部操作依赖 `HttpSession`，并按参与者/卖家身份校验。

| 路径 | 方法 | 功能 | 鉴权 |
|---|---|---|---|
| `/api/v1/orders` | POST | 创建商品订单并占用商品 | 会话 |
| `/api/v1/orders` | GET | 查看本人买卖订单 | 会话 |
| `/api/v1/orders/{orderId}` | GET | 查看订单详情 | 会话，参与者 |
| `/api/v1/orders/{orderId}/confirm` | POST | 卖家确认待处理订单 | 会话，卖家 |
| `/api/v1/orders/{orderId}/cancel` | POST | 取消或拒绝订单 | 会话，参与者 |
| `/api/v1/orders/{orderId}/complete` | POST | 卖家完成订单 | 会话，卖家 |

## POST /api/v1/orders — 创建商品订单并占用商品
**入口**：`OrderController.create`；成功状态 201。

| 位置 | 参数 | 类型 | 必填 | 规则/说明 |
|---|---|---|---|---|
| Header | Idempotency-Key | String | 是 | UUID 幂等键；重试保持一致 |

请求体 `CreateOrderRequest`：`productId: String`（必填，非空，商品业务 ID）、`contactName: String`（必填，非空，最多 40 字）、`contactPhone: String`（必填，非空，正则 `1[3-9]\\d{9}`）、`note: String`（可选，最多 500 字，交易备注）。响应 OrderView。

## GET /api/v1/orders — 查看当前用户订单
**入口**：`OrderController.mine`。无请求参数。响应 `Array<OrderView>`。

## GET /api/v1/orders/{orderId} — 查看订单详情
**入口**：`OrderController.get`。Path `orderId: String`（必填，订单业务 ID）。响应 OrderView。

## POST /api/v1/orders/{orderId}/confirm — 卖家确认待处理订单
**入口**：`OrderController.confirm`。Path `orderId: String`（必填）。无请求体。响应 OrderView。

## POST /api/v1/orders/{orderId}/cancel — 取消订单
**入口**：`OrderController.cancel`。Path `orderId: String`（必填）。可选请求体 `CancelOrderRequest`：`mutuallyAgreed: boolean`（字段，卖家取消已确认订单时表示双方已协商一致）；不提供请求体时按 false 处理。响应 OrderView。

## POST /api/v1/orders/{orderId}/complete — 卖家完成已确认订单
**入口**：`OrderController.complete`。Path `orderId: String`（必填）。无请求体。响应 OrderView。

## OrderView 响应字段
| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| orderId | String | 是 | 订单业务 ID |
| productId | String | 是 | 商品业务 ID |
| productTitle | String | 是 | 商品名称快照 |
| buyerId | String | 是 | 买家业务 ID |
| buyerName | String | 是 | 买家昵称 |
| sellerId | String | 是 | 卖家业务 ID |
| sellerName | String | 是 | 卖家昵称 |
| productPrice | BigDecimal | 是 | 下单时人民币价格 |
| contactName | String | 是 | 本次交易联系人 |
| contactPhone | String | 是 | 本次交易联系电话 |
| note | String | 是 | 交易备注（实际可能为空） |
| status | OrderStatus | 是 | `PENDING_CONFIRMATION`, `CONFIRMED`, `COMPLETED`, `CANCELLED` |
| cancelReason | String | 是 | 取消原因代码（非取消状态可能为空） |
| createTime | String | 是 | 创建时间 |
| updateTime | String | 是 | 更新时间 |

错误响应 `ApiError`：`code: String`（稳定错误代码，必填）、`message: String`（说明，必填）。
