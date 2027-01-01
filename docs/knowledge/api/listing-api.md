# 商品 API 文档

> 协议：HTTP REST；基础路径：`/api/v1/listings`、`/api/v1/admin/listings`
> 入口类：`ListingController`、`AdminListingController`
> 认证：浏览接口公开；写操作需会话登录；管理员下架需管理员角色。

| 路径 | 方法 | 功能 | 鉴权 |
|---|---|---|---|
| `/api/v1/listings` | GET | 浏览和筛选在售商品 | 否 |
| `/api/v1/listings/categories` | GET | 获取预置分类 | 否 |
| `/api/v1/listings/{productId}` | GET | 查看商品详情 | 否 |
| `/api/v1/listings` | POST | 发布商品并上传图片 | 会话 |
| `/api/v1/listings/{productId}` | PUT | 修改本人商品 | 会话 |
| `/api/v1/listings/{productId}` | DELETE | 下架本人商品 | 会话 |
| `/api/v1/admin/listings/{productId}/takedown` | POST | 下架违规商品 | 管理员 |

## GET /api/v1/listings — 浏览和筛选在售商品
**入口**：`ListingController.search`。Query 参数 `ListingSearchRequest`（全部可选）：`keyword: String`（最多 80 字，标题或描述关键词）、`category: ProductCategory`（商品分类）、`minPrice: BigDecimal`（不小于 0，最多 8 位整数/2 位小数）、`maxPrice: BigDecimal`（同上）、`page: Integer`（至少 1，缺省 1）、`size: Integer`（1–100，缺省 12）。最低价不得高于最高价。

响应 `PageResult<ListingView>`：`list: Array<ListingView>`（当前页数据）、`page: int`（页码）、`size: int`（每页条数）、`total: long`（匹配总数）、`pages: int`（总页数）。ListingView 字段见下。

## GET /api/v1/listings/categories — 获取预置分类
**入口**：`ListingController.categories`。无请求参数。响应 `Array<ProductCategory>`：`TEXTBOOK`, `ELECTRONICS`, `DAILY`, `CLOTHING`, `OTHER`。枚举源码没有解释各值的注释，含义待确认。

## GET /api/v1/listings/{productId} — 查看商品详情
**入口**：`ListingController.get`。Path `productId: String`（必填，商品业务 ID）。响应 ListingView。

## POST /api/v1/listings — 发布商品并上传图片
**入口**：`ListingController.create`；`multipart/form-data`；成功状态 201。

| 位置 | 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|---|
| Part | product | CreateListingRequest | 是 | 商品 JSON 资料 |
| Header | Idempotency-Key | String | 是 | UUID 幂等键，重试保持一致 |
| Part | images | Array<MultipartFile> | 否 | 商品图片 |

CreateListingRequest 字段：`title: String`（必填，非空，2–80 字）、`description: String`（必填，非空，5–2000 字）、`category: ProductCategory`（必填）、`price: BigDecimal`（必填，≥0.01，最多 8 位整数和 2 位小数）、`condition: ProductCondition`（必填）、`pickupLocation: String`（必填，非空，最多 120 字）。ProductCategory 值如上；ProductCondition 为 `NEW`, `LIKE_NEW`, `GOOD`, `FAIR`，枚举含义未在源码注明（待确认）。响应 ListingView。

## PUT /api/v1/listings/{productId} — 修改本人发布的商品
**入口**：`ListingController.update`。Path `productId: String`（必填）。Multipart part `product`（必填，UpdateListingRequest JSON），字段与 CreateListingRequest 相同，校验规则相同。响应 ListingView。

## DELETE /api/v1/listings/{productId} — 下架本人发布的商品
**入口**：`ListingController.takeDown`。Path `productId: String`（必填）。无请求体；成功 204，无响应体。

## POST /api/v1/admin/listings/{productId}/takedown — 下架违规商品
**入口**：`AdminListingController.takeDown`。Path `productId: String`（必填）。无请求体；成功 204，无响应体。

## ListingView 响应字段
| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| productId | String | 是 | 商品业务 ID |
| sellerId | String | 是 | 发布者业务 ID |
| sellerName | String | 是 | 发布者昵称 |
| title | String | 是 | 商品名称 |
| description | String | 是 | 商品情况描述 |
| category | ProductCategory | 是 | 商品分类 |
| price | BigDecimal | 是 | 人民币价格 |
| condition | ProductCondition | 是 | 商品成色 |
| pickupLocation | String | 是 | 校园取货地点 |
| status | ProductStatus | 是 | `ON_SALE`, `SOLD`, `OFF_SALE`, `RESERVED` |
| createTime | String | 是 | 发布时间 |
| images | Array<String> | 是 | 商品图片 URL 列表 |

错误响应 `ApiError`：`code: String`（稳定错误代码，必填）、`message: String`（说明，必填）。
