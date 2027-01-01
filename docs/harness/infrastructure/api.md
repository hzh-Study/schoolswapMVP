# HTTP API 规范

## 当前协议事实

- 后端提供 `/api/v1` HTTP/JSON API，接口清单见 `docs/knowledge/api/`。登录态由服务端 `HttpSession` 承载。
- 请求校验使用 Jakarta Validation；统一错误处理包含 `ApiError { code, message }`，请求体校验错误码为 `INVALID_ARGUMENT`。其余框架错误响应细节以知识库和具体测试核实。
- 商品创建/编辑使用 multipart；列表接口使用分页参数。当前 API 行为详见接口知识文件。
- 当前扫描未发现外部 HTTP 下游调用；开发代理将 `/api` 与 `/uploads` 转发到后端 8080。

## 变更约束

新增或修改接口时，应在需求规格中明确路径、方法、认证、校验、响应和错误语义，并同步接口知识。不得仅依据现状文档推断兼容保证。响应包装、分页边界与错误映射中未确认事项标记为 `<!-- TODO: 待确认 -->`。
