#!/bin/bash
# Installs the Android SDK in a Claude Code cloud session (Ubuntu 24.04, JDK 21 preinstalled).
# Run from the repository root: bash scripts/cloud-setup.sh
# Does nothing outside the cloud. Needs dl.google.com in the environment's allowed domains.
set -uo pipefail
[ "${CLAUDE_CODE_REMOTE:-}" = "true" ] || { echo "Not a cloud session, nothing to do."; exit 0; }

SDK=/opt/android-sdk
BASE=https://dl.google.com/android/repository
STAMP="$SDK/.ready-37.1-37.0.0"

install_sdk() {
  if ! curl -fsSI -m 20 "$BASE/repository2-3.xml" >/dev/null; then
    echo "BLOCKED: add dl.google.com to the environment's allowed domains." >&2; return 1
  fi
  command -v unzip >/dev/null || { apt-get update -qq && apt-get install -y -qq unzip >/dev/null; }
  local tmp ok=1 p; tmp=$(mktemp -d)
  get() { # zip sha1 destination
    curl -fsSL --retry 3 -o "$tmp/$1" "$BASE/$1" &&
      echo "$2  $tmp/$1" | sha1sum -c --quiet &&
      mkdir -p "$tmp/x-$1" "$(dirname "$3")" &&
      unzip -q "$tmp/$1" -d "$tmp/x-$1" &&
      rm -rf "$3" && mv "$tmp/x-$1"/* "$3"
  }
  local pids=()
  get platform-37.1_r01.zip            62aeba1ec09c2b1fdf888e79549daf678fa0d75f "$SDK/platforms/android-37.1" & pids+=($!)
  get build-tools_r37_linux.zip        70954e99f4c3d9d46ee70fa32624672fe7cd6ebe "$SDK/build-tools/37.0.0" & pids+=($!)
  get platform-tools_r37.0.4-linux.zip ea47cb02c83c6194957d618fe62c3d68bccd7f38 "$SDK/platform-tools" & pids+=($!)
  for p in "${pids[@]}"; do wait "$p" || ok=0; done
  rm -rf "$tmp"
  [ $ok = 1 ] && write_platform_metadata && touch "$STAMP"
}

# The platform zip has no package.xml (sdkmanager normally writes it), and AGP cannot read the
# minor API level "37.1" from the legacy metadata. Without this file it tries to reinstall the
# platform and stops at the licence prompt. Values come from repository2-3.xml.
write_platform_metadata() {
  cat > "$SDK/platforms/android-37.1/package.xml" <<'XML'
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<ns2:repository xmlns:ns2="http://schemas.android.com/repository/android/common/02" xmlns:sdk="http://schemas.android.com/sdk/android/repo/repository2/03">
  <localPackage path="platforms;android-37.1" obsolete="false">
    <type-details xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:type="sdk:platformDetailsType">
      <api-level>37.1</api-level><codename></codename><extension-level>23</extension-level><base-extension>true</base-extension><layoutlib api="15"/>
    </type-details>
    <revision><major>1</major></revision>
    <display-name>Android SDK Platform 37.1</display-name>
  </localPackage>
</ns2:repository>
XML
}

# Maven Central often answers 429 to shared cloud IPs. Try Google's official mirror first,
# through a Gradle init script on this VM only: the project's own repositories stay unchanged.
write_gradle_mirror() {
  mkdir -p "$HOME/.gradle/init.d"
  cat > "$HOME/.gradle/init.d/central-mirror.init.gradle.kts" <<'KTS'
val mirror = "https://maven-central.storage-download.googleapis.com/maven2/"
beforeSettings {
  pluginManagement.repositories { google(); maven(mirror) { name = "CentralMirror" }; gradlePluginPortal() }
  dependencyResolutionManagement.repositories { google(); maven(mirror) { name = "CentralMirror" } }
}
KTS
}

[ -f "$STAMP" ] || install_sdk || { echo "Android SDK install FAILED." >&2; exit 1; }
write_gradle_mirror
[ -f local.properties ] || echo "sdk.dir=$SDK" > local.properties
echo "Android SDK ready in $SDK"
