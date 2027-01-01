# 前端组件清单

前端根目录：`frontend/`（Vue 3，Vite）。扫描 `frontend/` 下 `.vue` 文件并排除依赖目录 `node_modules/`。当前应用入口由 `frontend/src/main.js` 挂载 `App.vue`。

## 页面组件

### `App.vue` — 校园二手交易主页面

- 路径：`frontend/src/App.vue`（267 行）
- Props：无 `defineProps` 或 `props` 声明。
- Emits：无 `defineEmits`、`emits` 或 `$emit` 声明。
- 内部状态：商品列表、用户与订单数据、筛选/分页、登录注册表单、商品编辑表单、个人资料和订单表单；弹窗开关、加载状态、提示与错误信息。
- 说明：集中实现商品浏览/搜索、登录注册、发布与编辑商品、下单、订单状态操作、个人资料更新及管理员用户和商品管理。页面直接调用 `/api/v1` 接口。没有导入本地子组件，主要界面和表单都在该单文件组件中。

## 深度组件

当前深度组件只有页面入口 `App.vue`，详见上方“页面组件”。

## 摘要

- `frontend/src/components/HelloWorld.vue`（95 行）：无 Props 或 Emits 声明；本地引入图片和 Vue/Vite 标识资源，包含一个 `count` ref。内容是 Vite/Vue 入门模板示例，不由当前 `App.vue` 页面导入。

## 索引

当前无其他 Vue/TSX/JSX 组件文件（不计 `node_modules/` 中的依赖模板）。
