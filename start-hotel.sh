#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

is_usable_jdk() {
  local home="$1"
  [[ -x "$home/bin/java" && -x "$home/bin/javac" ]] || return 1
  "$home/bin/java" -version >/dev/null 2>&1 || return 1
  "$home/bin/javac" -version >/dev/null 2>&1 || return 1
  local major
  major=$("$home/bin/javac" -version 2>&1 | awk '{print $2}' | cut -d. -f1)
  [[ "$major" =~ ^[0-9]+$ ]] && [[ "$major" -ge 17 ]]
}

JAVA_DIR=""
if [[ -n "${JAVA_HOME:-}" ]] && is_usable_jdk "$JAVA_HOME"; then
  JAVA_DIR="$JAVA_HOME"
fi

# On macOS, prefer installed JDK bundles over the obsolete Java browser plugin.
if [[ -z "$JAVA_DIR" && "$(uname -s)" == "Darwin" ]]; then
  for candidate in /Library/Java/JavaVirtualMachines/*/Contents/Home "$HOME"/Library/Java/JavaVirtualMachines/*/Contents/Home; do
    if is_usable_jdk "$candidate"; then
      JAVA_DIR="$candidate"
      break
    fi
  done
fi

if [[ -z "$JAVA_DIR" ]] && command -v javac >/dev/null 2>&1; then
  fallback=$(command -v javac)
  if [[ "$(uname -s)" == "Darwin" ]]; then
    # macOS /usr/bin/java can redirect to a bad legacy plugin. Check it before use.
    if javac -version >/dev/null 2>&1 && java -version >/dev/null 2>&1; then
      major=$(javac -version 2>&1 | awk '{print $2}' | cut -d. -f1)
      if [[ "$major" =~ ^[0-9]+$ && "$major" -ge 17 ]]; then
        JAVA_DIR="PATH"
      fi
    fi
  else
    major=$(javac -version 2>&1 | awk '{print $2}' | cut -d. -f1)
    if [[ "$major" =~ ^[0-9]+$ && "$major" -ge 17 ]]; then JAVA_DIR="PATH"; fi
  fi
fi

if [[ -z "$JAVA_DIR" ]]; then
  echo ""
  echo "ERROR: Cannot find a working Java JDK 17 or newer."
  echo "Your earlier Mac error was: Bad CPU type in executable."
  echo "Install a JDK matching your Mac (Apple Silicon or Intel):"
  echo "https://adoptium.net/temurin/releases/?version=21"
  echo "Then reopen VS Code and rerun: Terminal > Run Task > Start Hotel Inventory Website"
  echo "Do NOT use the old JavaAppletPlugin installation."
  exit 1
fi

if [[ "$JAVA_DIR" == "PATH" ]]; then
  JAVA_BIN="java"
  JAVAC_BIN="javac"
else
  JAVA_BIN="$JAVA_DIR/bin/java"
  JAVAC_BIN="$JAVA_DIR/bin/javac"
fi

echo "Using Java: $($JAVA_BIN -version 2>&1 | head -n 1)"
echo "Compiling the Hotel Inventory Java server..."
mkdir -p out
# All backend sources compile together, independently of the VS Code Java extension.
find server/src -name '*.java' -print0 | xargs -0 "$JAVAC_BIN" -encoding UTF-8 -d out

echo "Starting Hotel Inventory website. Keep this terminal open."
echo "The server will print the website URL after it starts."
exec "$JAVA_BIN" -cp "out:lib/*" hotel.Main
