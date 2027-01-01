# 基础设施规范

下列文件记录已核验的技术现状与需求评审关注点。当前行为不是自动生效的业务不变量；新增规范须在需求或明确决定中给出依据。

| 文件/目录 | 定位 | 加载时机 |
|---|---|---|
| [api.md](api.md) | REST 协议、认证、校验和接口变更 | 涉及 HTTP API 或错误处理时 |
| [concurrency.md](concurrency.md) | 事务、并发写与异步能力 | 涉及状态更新或并发时 |
| [database.md](database.md) | MySQL/H2、MyBatis、表结构与迁移 | 涉及数据模型或 SQL 时 |
| [security.md](security.md) | 会话认证、权限与敏感配置 | 涉及身份、权限或凭据时 |
| [logging.md](logging.md) | 已知日志能力与待确认观测策略 | 涉及异常、日志或追踪时 |
