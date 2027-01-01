# 前端代码质量配置现状

依据 `docs/knowledge/architecture.md`，扫描未发现 ESLint 或 Prettier 依赖/配置，也未发现其他前端专用代码风格配置。

## 评审约束

- 不宣称当前存在 ESLint、Prettier 或特定提交格式门禁。
- 若需求引入代码质量工具，规格需定义规则、执行入口与迁移范围；知识库按实际落地情况更新。
- `docs/harness/linters/` 中的 HelixHarness 检查只执行其脚本明确描述的检查，不替代项目源码 lint。

来源：`docs/knowledge/architecture.md`；规范证据边界：`docs/harness/index.md`。
