#!/usr/bin/env bash
set -euo pipefail

root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$root"

notices="THIRD-PARTY-NOTICES.md"
if [ ! -f "$notices" ]; then
  echo "Missing $notices" >&2
  exit 1
fi

log="$(mktemp)"
trap 'rm -f "$log"' EXIT

# Build the reactor so the CLI runtime dependencies can be resolved, then list them.
./mvnw -B -pl cli -am package dependency:list \
  -Dmaven.test.skip=true -DincludeScope=runtime > "$log"

coordinates="$(
  awk '
    /^\[INFO\][[:space:]]+[^[:space:]]+:[^[:space:]]+:jar:/ {
      for (i = 1; i <= NF; i++) {
        if ($i ~ /^[^:]+:[^:]+:jar:/) {
          print $i
          break
        }
      }
    }
  ' "$log" | sort -u
)"

missing=0
while IFS= read -r coordinate; do
  [ -n "$coordinate" ] || continue
  IFS=':' read -r group artifact type fourth fifth sixth <<< "$coordinate"
  [ "$type" = "jar" ] || continue
  if [ -n "${sixth:-}" ]; then
    version="$fifth"
  else
    version="$fourth"
  fi
  if [ "$group" = "com.github.whittlec" ]; then
    continue
  fi
  key="$group:$artifact:$version"
  if ! grep -Fq "\`$key\`" "$notices"; then
    echo "Missing license notice for $key" >&2
    missing=1
  fi
done <<< "$coordinates"

if [ "$missing" -ne 0 ]; then
  echo "Update $notices for the dependencies above." >&2
  exit 1
fi

echo "All runtime dependency licenses are listed in $notices."
