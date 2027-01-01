# 数据库规范

## 当前数据源

当前应用使用单一默认数据源，默认连接 MySQL；测试 profile 使用 H2。MyBatis 通过 XML mapper 执行 SQL，PageHelper 负责分页。HikariCP 当前配置 maximum pool 10、minimum idle 2、connection timeout 3000ms；无多数据源或读写分离证据。

## 数据模型事实

当前 schema 包含 `ss_user`、`ss_product`、`ss_product_image`、`ss_order` 四表。业务关联通过 ID 字段实现，DDL 未声明外键；字段、索引与状态定义见 `docs/knowledge/database/index.md` 和 `database/er.md`。

## 变更要求

数据库变更须由需求规格说明迁移和兼容影响，并同步数据库设计知识。参数化 SQL、索引与事务策略按变更场景评审；不得把当前表字段、索引数量或查询实现视为不可变规则。生产迁移流程和数据保留约束尚待确认。
