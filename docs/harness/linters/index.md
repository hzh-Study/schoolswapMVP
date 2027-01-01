# 检查入口

| 文件/目录 | 定位 | 加载时机 |
|---|---|---|
| [invariant-check.py](invariant-check.py) | 检查已确认不变量；当前无自动化业务规则时明确提示并成功退出 | 修改业务逻辑或不变量时 |
| [spec-sync-check.py](spec-sync-check.py) | warning-only 提醒代码与任务/验证证据可能脱节 | 修改代码或规格证据时 |

通过项目 Python 3.10+ 运行。脚本从自身位置解析项目根，不依赖当前工作目录。
