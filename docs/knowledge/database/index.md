# 数据模型清单

> 生成时间：2027-01-01
> 数据表总数：4 张
> 结构依据：`backend/src/main/resources/db/schema.sql`（MySQL 主 schema）；`schema-h2.sql` 为 H2 测试 schema。字段类型、默认值和索引按 MySQL schema 记录。Mapper XML 用于核对实际访问字段与查询关系。DDL 未声明外键约束。

## 1. 表清单总览

| 序号 | 表名 | 中文名称 | 核心字段 | 分库分表 | 数据源 | 所属模块 |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | ss_user | 用户表 | id, user_id, username, role, account_status | 无 | 默认数据源（MySQL；测试环境 H2） | 用户认证与管理 |
| 2 | ss_product | 商品表 | id, product_id, seller_id, title, category, price, product_status | 无 | 默认数据源（MySQL；测试环境 H2） | 商品发布与浏览 |
| 3 | ss_product_image | 商品图片表 | id, image_id, product_id, relative_path, sort_no | 无 | 默认数据源（MySQL；测试环境 H2） | 商品发布与浏览 |
| 4 | ss_order | 订单表 | id, order_id, product_id, buyer_id, seller_id, product_price, order_status | 无 | 默认数据源（MySQL；测试环境 H2） | 订单交易 |

## 2. 表字段详情

### 2.1 ss_user（用户表）

| 字段名 | 数据类型 | 允许为空 | 默认值 | 字段含义 | 枚举值说明 |
| :--- | :--- | :---: | :--- | :--- | :--- |
| id | BIGINT | 否 | AUTO_INCREMENT | 自增主键 | - |
| user_id | VARCHAR(36) | 否 | - | 用户业务 ID | - |
| username | VARCHAR(32) | 否 | - | 登录用户名 | - |
| password_hash | VARCHAR(100) | 否 | - | 密码哈希 | - |
| display_name | VARCHAR(40) | 否 | - | 用户昵称 | - |
| phone | VARCHAR(20) | 否 | - | 联系电话 | - |
| role | TINYINT | 否 | 0 | 用户角色 | 0:普通用户、1:管理员 |
| account_status | TINYINT | 否 | 0 | 账号状态 | 0:正常、1:停用 |
| is_deleted | TINYINT(1) | 否 | 0 | 逻辑删除标记 | - |
| create_time | DATETIME | 否 | CURRENT_TIMESTAMP | 创建时间 | - |
| update_time | DATETIME | 否 | CURRENT_TIMESTAMP（更新时自动刷新） | 更新时间 | - |

**索引**

| 索引名 | 类型 | 字段 | 说明 |
| :--- | :--- | :--- | :--- |
| PRIMARY | 主键 | id | - |
| uk_user_id | 唯一索引 | user_id | 用户业务 ID 唯一 |
| uk_username | 唯一索引 | username | 登录用户名唯一 |
| idx_account_status | 普通索引 | account_status | 按账号状态查询 |

### 2.2 ss_product（商品表）

| 字段名 | 数据类型 | 允许为空 | 默认值 | 字段含义 | 枚举值说明 |
| :--- | :--- | :---: | :--- | :--- | :--- |
| id | BIGINT | 否 | AUTO_INCREMENT | 自增主键 | - |
| product_id | VARCHAR(36) | 否 | - | 商品业务 ID | - |
| seller_id | VARCHAR(36) | 否 | - | 卖家用户业务 ID | - |
| request_id | VARCHAR(36) | 否 | - | 发布请求 ID，用于幂等 | - |
| request_fingerprint | CHAR(64) | 否 | - | 发布请求内容指纹 | - |
| title | VARCHAR(80) | 否 | - | 商品标题 | - |
| description | VARCHAR(2000) | 否 | - | 商品描述 | - |
| category | VARCHAR(24) | 否 | - | 商品分类 | - |
| price | DECIMAL(10,2) | 否 | - | 商品价格 | - |
| product_condition | VARCHAR(16) | 否 | - | 商品成色 | - |
| pickup_location | VARCHAR(120) | 否 | - | 交接地点 | - |
| product_status | TINYINT | 否 | 0 | 商品状态 | 0:在售、1:已售、2:已下架、3:订单占用 |
| is_deleted | TINYINT(1) | 否 | 0 | 逻辑删除标记 | - |
| create_time | DATETIME | 否 | CURRENT_TIMESTAMP | 创建时间 | - |
| update_time | DATETIME | 否 | CURRENT_TIMESTAMP（更新时自动刷新） | 更新时间 | - |

**索引**

| 索引名 | 类型 | 字段 | 说明 |
| :--- | :--- | :--- | :--- |
| PRIMARY | 主键 | id | - |
| uk_product_id | 唯一索引 | product_id | 商品业务 ID 唯一 |
| uk_product_seller_request | 唯一索引 | seller_id, request_id | 卖家范围内发布请求幂等唯一 |
| idx_category_status_time | 普通索引 | category, product_status, create_time | 分类、状态与创建时间查询 |
| idx_seller_status | 普通索引 | seller_id, product_status | 按卖家和状态查询 |

### 2.3 ss_product_image（商品图片表）

| 字段名 | 数据类型 | 允许为空 | 默认值 | 字段含义 | 枚举值说明 |
| :--- | :--- | :---: | :--- | :--- | :--- |
| id | BIGINT | 否 | AUTO_INCREMENT | 自增主键 | - |
| image_id | VARCHAR(36) | 否 | - | 图片业务 ID | - |
| product_id | VARCHAR(36) | 否 | - | 所属商品业务 ID | - |
| relative_path | VARCHAR(255) | 否 | - | 图片相对路径 | - |
| sort_no | TINYINT | 否 | 0 | 图片排序号 | - |
| is_deleted | TINYINT(1) | 否 | 0 | 逻辑删除标记 | - |
| create_time | DATETIME | 否 | CURRENT_TIMESTAMP | 创建时间 | - |
| update_time | DATETIME | 否 | CURRENT_TIMESTAMP（更新时自动刷新） | 更新时间 | - |

**索引**

| 索引名 | 类型 | 字段 | 说明 |
| :--- | :--- | :--- | :--- |
| PRIMARY | 主键 | id | - |
| uk_image_id | 唯一索引 | image_id | 图片业务 ID 唯一 |
| idx_product_sort | 普通索引 | product_id, sort_no | 按商品及顺序读取图片 |

### 2.4 ss_order（订单表）

| 字段名 | 数据类型 | 允许为空 | 默认值 | 字段含义 | 枚举值说明 |
| :--- | :--- | :---: | :--- | :--- | :--- |
| id | BIGINT | 否 | AUTO_INCREMENT | 自增主键 | - |
| order_id | VARCHAR(36) | 否 | - | 订单业务 ID | - |
| product_id | VARCHAR(36) | 否 | - | 商品业务 ID | - |
| buyer_id | VARCHAR(36) | 否 | - | 买家用户业务 ID | - |
| seller_id | VARCHAR(36) | 否 | - | 卖家用户业务 ID | - |
| product_price | DECIMAL(10,2) | 否 | - | 下单时商品价格 | - |
| contact_name | VARCHAR(40) | 否 | - | 交易联系人 | - |
| contact_phone | VARCHAR(20) | 否 | - | 联系电话 | - |
| note | VARCHAR(500) | 否 | '' | 订单备注 | - |
| request_id | VARCHAR(36) | 否 | - | 下单请求 ID，用于幂等 | - |
| request_fingerprint | CHAR(64) | 否 | - | 下单请求内容指纹 | - |
| order_status | TINYINT | 否 | 0 | 订单状态 | 0:待确认、1:已确认、2:已完成、3:已取消 |
| cancel_reason | VARCHAR(32) | 否 | '' | 取消原因代码 | - |
| is_deleted | TINYINT(1) | 否 | 0 | 逻辑删除标记 | - |
| create_time | DATETIME | 否 | CURRENT_TIMESTAMP | 创建时间 | - |
| update_time | DATETIME | 否 | CURRENT_TIMESTAMP（更新时自动刷新） | 更新时间 | - |

**索引**

| 索引名 | 类型 | 字段 | 说明 |
| :--- | :--- | :--- | :--- |
| PRIMARY | 主键 | id | - |
| uk_order_id | 唯一索引 | order_id | 订单业务 ID 唯一 |
| uk_order_buyer_request | 唯一索引 | buyer_id, request_id | 买家范围内下单请求幂等唯一 |
| idx_buyer_status_time | 普通索引 | buyer_id, order_status, create_time | 买家订单状态及时间查询 |
| idx_seller_status_time | 普通索引 | seller_id, order_status, create_time | 卖家订单状态及时间查询 |
| idx_product_status | 普通索引 | product_id, order_status | 商品及订单状态查询 |

## 3. 关系与存储说明

DDL 未定义外键约束。Mapper XML 展示了以下按业务 ID 执行的逻辑关联：商品卖家 `ss_product.seller_id → ss_user.user_id`；商品图片 `ss_product_image.product_id → ss_product.product_id`；订单 `ss_order.product_id → ss_product.product_id`，以及 `buyer_id`、`seller_id` 分别关联 `ss_user.user_id`。未发现分库分表配置或多数据源配置；配置使用一个默认数据源，默认 MySQL，测试 profile 使用 H2。

*共计 4 张数据表*
