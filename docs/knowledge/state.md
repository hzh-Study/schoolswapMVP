# 前端状态管理

> 生成时间：2027-01-01
> 状态管理方案：无全局状态管理（Vue 3 组件本地响应式状态）
> Store 总数：0

## Store 清单

项目未定义 Vuex、Pinia、Redux、Zustand 或其他全局 store。`frontend/src/main.js` 直接创建并挂载 Vue 应用，没有注册全局状态插件。

## 详细说明

当前业务状态位于 `frontend/src/App.vue` 的 `<script setup>` 中，通过 `ref`、`reactive` 和 `computed` 在该组件内维护，包括商品列表、用户和订单数据、筛选条件、表单数据、弹窗开关及加载/提示状态。这些状态是组件本地状态，不构成可跨组件共享的全局 store。

`frontend/src/components/HelloWorld.vue` 使用 `ref` 保存示例计数器，也属于组件本地状态。

## 跨 Store 关系

无全局 store，因此无跨 Store 关系。
