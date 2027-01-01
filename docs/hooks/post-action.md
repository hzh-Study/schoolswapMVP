# 写后快速检查

写入或编辑后可由项目 hooks 调用 `docs/harness/linters/invariant-check.py` 与 `spec-sync-check.py`。前者在存在已确认规则时执行检查；当前没有业务不变量规则。后者为 warning-only，提示活动需求的任务和验证证据可能脱节，不构成阻断门禁。
