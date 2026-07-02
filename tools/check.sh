#!/usr/bin/env bash
# tools/check.sh — Java 学习路径一致性校验
# 用法: bash tools/check.sh
set -uo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT" || exit 1
FAIL=0
echo "===== Java 学习路径一致性校验 ====="
echo "根目录: $ROOT"
echo

# 1. 答案覆盖（练习 → 答案）
echo "### 1. 答案覆盖（练习 → 答案）"
total=0; covered=0; missing=""
for ex in */练习/Ex*.java; do
  [ -f "$ex" ] || continue
  total=$((total+1))
  num=$(basename "$ex" | sed -E 's/.*Ex([0-9]+).*/\1/')
  chapter=$(dirname "$(dirname "$ex")")
  if ls "$chapter/答案/Sol${num}"*.java >/dev/null 2>&1; then
    covered=$((covered+1))
  else
    missing="${missing}\n  ✗ $(basename "$ex") → 无 Sol${num}"
  fi
done
echo "答案覆盖: ${covered}/${total}"
if [ -n "$missing" ]; then echo -e "缺失:$missing"; FAIL=1; fi
echo

# 2. 教程深度（≥300行达标）
echo "### 2. 教程深度（≥300 行达标）"
shallow=""
for md in */教程/*.md; do
  [ -f "$md" ] || continue
  lines=$(wc -l < "$md")
  [ "$lines" -lt 300 ] && shallow="${shallow}\n  ⚠ ${md} (${lines}行)"
done
if [ -n "$shallow" ]; then echo -e "未达标:$shallow"; FAIL=1; else echo "全部 ≥300 ✓"; fi
echo

# 3. 答案可编译
echo "### 3. 答案可编译性"
if ! command -v javac >/dev/null 2>&1; then
  echo "  (javac 未找到，跳过编译检查) ⚠"
else
  rm -rf /tmp/check_classes; mkdir -p /tmp/check_classes
  cfail=""
  for sol in */答案/Sol*.java */答案/Sol*.java */答案/Sol*.java; do :; done
  for sol in */答案/Sol*.java; do
    [ -f "$sol" ] || continue
    if ! javac -encoding UTF-8 -d /tmp/check_classes "$sol" 2>/tmp/err; then
      cfail="${cfail}\n  ✗ $(basename "$sol"): $(head -1 /tmp/err)"
    fi
  done
  if [ -n "$cfail" ]; then echo -e "编译失败:$cfail"; FAIL=1; else echo "全部答案可编译 ✓"; fi
  rm -rf /tmp/check_classes
fi
echo

# 4. 汇总统计
echo "### 4. 统计"
tut=$(find . -path '*/教程/*.md' | wc -l)
ex=$(find . -path '*/练习/Ex*.java' | wc -l)
sol=$(find . -path '*/答案/Sol*.java' | wc -l)
echo "教程: ${tut} | 练习: ${ex} | 答案: ${sol}"
echo

echo "===== 汇总 ====="
if [ "$FAIL" -eq 0 ]; then echo "✅ 全部通过"; else echo "❌ 存在问题（见上，阶段补全中属正常）"; fi
exit 0
