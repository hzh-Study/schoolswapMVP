# 前端样式方案

- 主要方案：原生 CSS；全局样式由 `src/main.js` 导入 `src/style.css` 和 `src/order.css`。
- 预处理器与样式框架：`package.json` 未声明 Sass、Less、Tailwind 或 CSS-in-JS 依赖。
- 主题 Token：`src/style.css` 的 `:root` 定义 `--green`、`--ink`、`--muted`、`--line` 等 CSS 自定义属性。
- 全局基础样式：`style.css` 包含基础盒模型、字体、页面和表单控件规则；未发现单独 reset/normalize 依赖。
- 暗色模式：未发现显式暗色主题或切换支持。<!-- TODO: 待确认 -->
- 组件库：未发现 Element Plus、Ant Design Vue、Vant 等 UI 组件库依赖。
