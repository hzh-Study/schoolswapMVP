# 前端构建现状与评审约束

## 当前配置

依据 `docs/knowledge/build.md`：前端使用 npm 和 Vite，配置为 `frontend/vite.config.js`，脚本包括 `dev`、`build`、`preview` 与 `test:browser`。Vite 开发代理把 `/api`、`/uploads` 转发至 `http://localhost:8080`。该扫描未确认输出目录、代码分割、自定义环境文件或性能策略。

## 评审约束

- 构建或代理变更需检查前后端本地联调兼容性；依据项目已确认的全栈边界，见 `docs/knowledge/architecture.md`。
- 不把未扫描到的构建选项当作现有配置或必须添加的规则。产物路径、环境变量与分块策略须由具体发布需求明确。
- 项目命令和当前配置以 `docs/knowledge/build.md` 为行为证据；变更后同步更新该知识叶子。
