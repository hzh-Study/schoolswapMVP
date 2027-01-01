#!/usr/bin/env python3
"""Check confirmed project invariants; no rules are confirmed yet."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
RULES = ROOT / "docs/harness/invariants/biz.md"


def main() -> int:
    if not RULES.is_file():
        print(f"ERROR: invariant rules file missing: {RULES}")
        return 1
    print("No confirmed invariant check rules; no checks to run.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
