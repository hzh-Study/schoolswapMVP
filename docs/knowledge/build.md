# 前端构建配置

## 环境

- 包管理器：npm（依据 `package-lock.json`）。
- Node.js 版本要求：未在 `frontend/package.json` 的 `engines`、`frontend/README.md` 或项目入口 `AGENTS.md` 中找到明确版本声明。
- 开发服务器命令：`npm run dev`（脚本 `dev` 调用 Vite）。
- 开发服务器端口：未显式配置，使用 Vite 默认端口 5173。

## 脚本

| 命令 | 用途 |
| --- | --- |
| `npm run dev` | 启动 Vite 开发服务器 |
| `npm run build` | 执行 `vite build` |
| `npm run preview` | 执行 `vite preview` |
| `npm run test:browser` | 执行 Playwright 浏览器冒烟脚本 |

## Vite 配置

- 配置文件：`frontend/vite.config.js`。
- 插件：`@vitejs/plugin-vue`。
- 开发代理：`/api` 与 `/uploads` 转发至 `http://localhost:8080`。
- 别名、额外环境变量加载、代码分割或其他优化策略：未显式配置。
