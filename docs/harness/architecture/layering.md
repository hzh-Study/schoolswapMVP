# 前端分层与现状边界

## 已确认项目边界

- 依据 `docs/knowledge/structure.md`，入口位于 `frontend/src/main.js`，主要页面和交互集中于 `frontend/src/App.vue`；目前没有独立 `pages/`、`router/`、`store/`、`api/` 或 `utils/` 目录。
- 依据 `docs/knowledge/components.md`，扫描到 2 个 Vue 单文件组件：页面 `App.vue` 和未由页面导入的 `components/HelloWorld.vue` 示例。尚无证据支持把模板中的四层目录结构描述为当前架构。
- 依据 `docs/knowledge/api-endpoints.md`，请求封装与端点调用当前位于 `App.vue`，Vite 仅代理 `/api` 与 `/uploads`。

## 评审约束

这些条目描述扫描到的现状，不要求后续需求永久保持现有目录或拆分方式。新增/调整边界应由需求规格说明，并评审对现有 Vue 入口、页面及 API 调用的兼容影响。来源：当前项目约束入口 `docs/harness/index.md` 的证据边界。

建议评审时检查依赖方向与循环引用；新建分层或抽取模块应由具体需求决定，不以本文件强制某种目录模板。
