#!/usr/bin/env bash
# Use project-local JDK 8 when macOS has no system Java (common on fresh Mac installs).
# Usage: source scripts/ensure-java8.sh   (works in bash or zsh)
set -euo pipefail

IS_SOURCED=0
if [ -n "${BASH_VERSION:-}" ]; then
  SCRIPT_PATH="${BASH_SOURCE[0]}"
  [[ "${BASH_SOURCE[0]}" != "${0}" ]] && IS_SOURCED=1
elif [ -n "${ZSH_VERSION:-}" ]; then
  SCRIPT_PATH="${(%):-%x}"
  [[ "$ZSH_EVAL_CONTEXT" == *:file* ]] && IS_SOURCED=1
else
  SCRIPT_PATH="$0"
fi

ROOT="$(cd "$(dirname "$SCRIPT_PATH")/.." && pwd)"
LOCAL_JDK="$ROOT/.jdk/jdk8u492-b09/Contents/Home"

if [ -x "$LOCAL_JDK/bin/java" ]; then
  export JAVA_HOME="$LOCAL_JDK"
  export PATH="$JAVA_HOME/bin:$PATH"
  if [[ "$IS_SOURCED" -eq 1 ]]; then return 0; fi
  exit 0
fi

if /usr/libexec/java_home -v 1.8 >/dev/null 2>&1; then
  export JAVA_HOME="$(/usr/libexec/java_home -v 1.8)"
  export PATH="$JAVA_HOME/bin:$PATH"
  if [[ "$IS_SOURCED" -eq 1 ]]; then return 0; fi
  exit 0
fi

echo "No Java 8 found. Install one of:" >&2
echo "  1. brew install --cask temurin@8   (requires sudo)" >&2
echo "  2. Download JDK 8 into $ROOT/.jdk/ — see scripts/README-java.md" >&2
if [[ "$IS_SOURCED" -eq 1 ]]; then return 1; fi
exit 1
