#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

if [[ -n "${XCODEGEN_BIN:-}" ]]; then
  :
elif command -v xcodegen >/dev/null 2>&1; then
  XCODEGEN_BIN="$(command -v xcodegen)"
elif [[ -x /opt/homebrew/bin/xcodegen ]]; then
  XCODEGEN_BIN=/opt/homebrew/bin/xcodegen
elif [[ -x /usr/local/bin/xcodegen ]]; then
  XCODEGEN_BIN=/usr/local/bin/xcodegen
else
  echo "error: xcodegen not found. Install it with 'brew install xcodegen' or set XCODEGEN_BIN." >&2
  exit 127
fi

"$XCODEGEN_BIN" generate --spec project.yml

xcodebuild_clean() {
  env -i PATH="/usr/bin:/bin:/usr/sbin:/sbin" HOME="$HOME" /usr/bin/xcodebuild "$@"
}

rm -rf \
  build/device \
  build/simulator \
  build/AltcraftKmpBridge.xcframework

xcodebuild_clean \
  -project AltcraftKmpBridge.xcodeproj \
  -scheme AltcraftKmpBridge \
  -configuration Release \
  -sdk iphoneos \
  -derivedDataPath build/device \
  ARCHS=arm64 \
  ONLY_ACTIVE_ARCH=NO \
  CODE_SIGNING_ALLOWED=NO \
  build

xcodebuild_clean \
  -project AltcraftKmpBridge.xcodeproj \
  -scheme AltcraftKmpBridge \
  -configuration Release \
  -sdk iphonesimulator \
  -derivedDataPath build/simulator \
  ARCHS="arm64 x86_64" \
  ONLY_ACTIVE_ARCH=NO \
  CODE_SIGNING_ALLOWED=NO \
  build

xcodebuild_clean -create-xcframework \
  -framework build/device/Build/Products/Release-iphoneos/AltcraftKmpBridge.framework \
  -framework build/simulator/Build/Products/Release-iphonesimulator/AltcraftKmpBridge.framework \
  -output build/AltcraftKmpBridge.xcframework
