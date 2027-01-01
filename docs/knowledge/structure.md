# 前端项目结构

## 顶层结构（`frontend/`）

```text
frontend/
├── public/                 # 静态资源，构建时原样提供
├── scripts/                # 辅助脚本，含浏览器冒烟脚本
├── src/
│   ├── assets/             # 由应用引用的图片与资源
│   ├── components/         # 可复用 Vue 组件
│   ├── App.vue             # 根组件与当前主要页面/交互
│   ├── main.js             # 创建 Vue 应用并挂载
│   ├── style.css           # 主全局样式
│   └── order.css           # 订单相关样式
├── index.html              # Vite HTML 入口
├── package.json            # 依赖与脚本
└── vite.config.js          # Vite 配置
```

## 关键目录与约定

- `src/main.js` 导入全局样式、根组件并将应用挂载到 `#app`。
- `src/App.vue` 承载主要界面和交互；`src/components/` 为组件目录。
- 当前未见独立 `pages/`、`router/`、`store/`、`api/` 或 `utils/` 目录；相关逻辑目前集中在 `App.vue`。
- 组件使用 Vue 单文件组件 `.vue`；文件名采用 PascalCase（例如 `App.vue`、`HelloWorld.vue`）。
- 未发现 TypeScript、monorepo 或多应用子包配置。
