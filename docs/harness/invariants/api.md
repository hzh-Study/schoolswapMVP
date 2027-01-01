# API 调用规约

## 当前扫描证据

依据 `docs/knowledge/api-endpoints.md`，前端通过浏览器原生 `fetch`，通用 `api(url, options = {})` 封装位于 `frontend/src/App.vue`。请求默认带 `credentials: 'include'`；204 返回 `null`，JSON 响应解析为 JSON，非成功响应抛出错误。没有独立 API 模块、拦截器或静态请求/响应类型。

## 评审约束

- API 变更需对照后端接口规格，说明请求参数、响应处理、会话凭据和错误呈现影响。
- 目前的 fetch 封装、cookie 会话和错误处理是行为证据，不构成固定封装形式或重试/缓存策略。
- 变更接口封装或端点时同步更新 `docs/knowledge/api-endpoints.md`。

证据边界来源：`docs/harness/index.md`。
