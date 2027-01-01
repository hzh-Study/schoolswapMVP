# 状态管理规约

## 当前扫描证据

依据 `docs/knowledge/state.md`，未发现全局 store；`App.vue` 使用 Vue `ref`、`reactive`、`computed` 管理页面内业务与交互状态，示例组件也有本地 `ref`。

## 评审约束

- 当前组件本地状态是现状，不构成必须保留的全局状态边界。
- 新需求需说明状态归属、共享范围及派生数据来源；引入共享状态时评估组件耦合和迁移影响。
- 变更状态方案后更新 `docs/knowledge/state.md`。

来源：`docs/knowledge/state.md`；规范证据边界：`docs/harness/index.md`。
