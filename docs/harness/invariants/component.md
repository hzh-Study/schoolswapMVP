# 组件开发规约

## 当前扫描证据

依据 `docs/knowledge/components.md`，组件文件采用 Vue 单文件组件 `.vue`，扫描到 `App.vue` 与 `components/HelloWorld.vue` 两个组件。`App.vue` 没有声明 Props 或 Emits，承载主要页面交互；示例组件未被当前页面导入。

## 评审约束

- 组件新增、拆分或复用的边界由需求明确；评审关注页面行为和所有已识别引用方的影响。
- 文件名与组件职责应清楚一致；当前 PascalCase 命名是扫描到的现状依据（`docs/knowledge/structure.md`），不是不可变业务规则。
- Props、事件及复用要求需结合实际接口设计评审，不套用未被项目确认的数量阈值或回调命名规定。

证据边界来源：`docs/harness/index.md`。
