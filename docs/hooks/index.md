# Hooks 与工作流检查

- **Runtime hooks**：宿主在文件写入后调用项目 linter；当前 Codex 项目配置由父流程按 Host Kit 合并。
- **Workflow gates**：Propose、Apply、Archive 在各自阶段检查规格、实现和验证证据。
- **Review checklist**：代码评审按 [CR 检查清单](cr-checklist.md) 核对约束和证据。

本阶段已生成 `invariant-check.py` 与 `spec-sync-check.py`；项目 hook 的实际合并仍由父流程执行并验收。
