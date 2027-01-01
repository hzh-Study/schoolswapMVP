# API 接口清单

> 生成时间：2027-01-01
> 信息来源：代码扫描（准确性依赖注解完整性）
> 接口总数：20 个（HTTP REST: 20 个，Thrift: 0 个，gRPC: 0 个，Dubbo: 0 个）
> 认证方式：控制器从 `HttpSession` 读取 `userId`；业务服务执行登录态/角色检查。

## 模块索引

| 序号 | 模块 | 协议 | 接口数 | 详情文件 |
| :--- | :--- | :--- | ---: | :--- |
| 1 | 账号与用户管理 | HTTP REST | 7 | [auth-api.md](./auth-api.md) |
| 2 | 商品 | HTTP REST | 7 | [listing-api.md](./listing-api.md) |
| 3 | 订单 | HTTP REST | 6 | [order-api.md](./order-api.md) |

> 错误响应：`ApiError { code: String, message: String }`；请求体校验错误使用 `INVALID_ARGUMENT`。其他框架错误响应未确认。
