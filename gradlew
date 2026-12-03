#!/usr/bin/env sh
set -eu
ROOT="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
VER="8.1.1"
DIST="$ROOT/.gradle-dist/gradle-$VER"
if [ ! -x "$DIST/bin/gradle" ]; then
  mkdir -p "$ROOT/.gradle-dist"
  ZIP="$ROOT/.gradle-dist/gradle-$VER-bin.zip"
  if command -v curl >/dev/null 2>&1; then curl -fL "https://services.gradle.org/distributions/gradle-$VER-bin.zip" -o "$ZIP"; else echo 'curl is required to download Gradle' >&2; exit 1; fi
  unzip -oq "$ZIP" -d "$ROOT/.gradle-dist"
fi
exec "$DIST/bin/gradle" -p "$ROOT" "$@"
