# ER 关系图

> 生成时间：2027-01-01
> 说明：按业务模块分区展示，聚焦核心关联字段，省略纯审计字段。图中关系是 Mapper 查询体现的逻辑关联；DDL 未声明外键约束。

---

## 模块一：用户与商品

**包含表**：ss_user、ss_product、ss_product_image

**关系说明**：
- `ss_user` 1:N `ss_product`：商品 Mapper 通过卖家业务 ID 关联用户。
- `ss_product` 1:N `ss_product_image`：图片 Mapper 以商品业务 ID 查询图片。

```mermaid
erDiagram
    ss_user ||--o{ ss_product : "seller_id → user_id"
    ss_product ||--o{ ss_product_image : "product_id"

    ss_user {
        bigint id PK
        varchar(36) user_id UK "用户业务ID"
        varchar(32) username UK "登录用户名"
        tinyint role "0普通用户 1管理员"
        tinyint account_status "0正常 1停用"
    }
    ss_product {
        bigint id PK
        varchar(36) product_id UK "商品业务ID"
        varchar(36) seller_id "卖家用户业务ID"
        varchar(80) title "商品标题"
        varchar(24) category "商品分类"
        decimal(10,2) price "价格"
        tinyint product_status "0在售 1已售 2下架 3订单占用"
    }
    ss_product_image {
        bigint id PK
        varchar(36) image_id UK "图片业务ID"
        varchar(36) product_id "商品业务ID"
        varchar(255) relative_path "图片相对路径"
        tinyint sort_no "排序号"
    }
```

---

## 模块二：订单交易

**包含表**：ss_order

**关系说明**：
- `ss_order` N:1 `ss_product`：订单 Mapper 通过商品业务 ID 读取商品信息。
- `ss_order` N:1 `ss_user`（买家）及 N:1 `ss_user`（卖家）：订单 Mapper 分别按买家、卖家业务 ID 关联用户信息。

```mermaid
erDiagram
    ss_user ||--o{ ss_order : "buyer_id → user_id"
    ss_user ||--o{ ss_order : "seller_id → user_id"
    ss_product ||--o{ ss_order : "product_id"

    ss_order {
        bigint id PK
        varchar(36) order_id UK "订单业务ID"
        varchar(36) product_id "商品业务ID"
        varchar(36) buyer_id "买家用户业务ID"
        varchar(36) seller_id "卖家用户业务ID"
        decimal(10,2) product_price "下单时价格"
        tinyint order_status "0待确认 1已确认 2已完成 3已取消"
    }
```

---

## 跨模块关联

**说明**：以下逻辑关联跨越用户、商品与订单模块；DDL 未声明外键约束。

| 主表 | 关联表 | 关联字段 | 关系 | 跨模块含义 |
| :--- | :--- | :--- | :--- | :--- |
| ss_product | ss_user | ss_product.seller_id → ss_user.user_id | N:1 | 商品归属卖家 |
| ss_order | ss_product | ss_order.product_id → ss_product.product_id | N:1 | 订单对应商品 |
| ss_order | ss_user | ss_order.buyer_id → ss_user.user_id | N:1 | 订单买家 |
| ss_order | ss_user | ss_order.seller_id → ss_user.user_id | N:1 | 订单卖家 |
