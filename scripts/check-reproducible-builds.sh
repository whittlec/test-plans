#!/usr/bin/env bash
set -euo pipefail

root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$root"

first="$(mktemp -d)"
second="$(mktemp -d)"
trap 'rm -rf "$first" "$second"' EXIT

hash_jar() {
  if command -v sha256sum >/dev/null 2>&1; then
    sha256sum "$1"
  else
    shasum -a 256 "$1"
  fi
}

build_and_collect() {
  local dest="$1"
  ./mvnw -B -DskipTests clean package > "$dest/build.log" 2>&1
  : > "$dest/hashes.txt"
  while IFS= read -r jar; do
    [ -n "$jar" ] || continue
    hash_jar "$jar" >> "$dest/hashes.txt"
    mkdir -p "$dest/$(dirname "$jar")"
    cp "$jar" "$dest/$jar"
  done < <(find . -path '*/target/*.jar' -type f | sort)
}

build_and_collect "$first"
build_and_collect "$second"

if [ ! -s "$first/hashes.txt" ]; then
  echo "No JARs were built." >&2
  exit 1
fi

if ! diff -u "$first/hashes.txt" "$second/hashes.txt"; then
  echo "JARs differ between two clean builds." >&2
  exit 1
fi

echo "Two clean builds produced identical JARs:"
cat "$first/hashes.txt"
