#!/usr/bin/env bash
set -e
cd /run/media/dolphin/SeaGate/bbk-rc58
SDK="/run/media/dolphin/SeaGate/android-sdk"
BT="$SDK/build-tools/34.0.0"
PLATFORM="$SDK/platforms/android-34/android.jar"

rm -rf build && mkdir -p build/gen build/obj build/res build/apk releases
"$BT/aapt2" compile --dir res -o build/res/res.zip
"$BT/aapt2" link -I "$PLATFORM" --manifest AndroidManifest.xml -o build/unaligned.apk build/res/res.zip --java build/gen
javac --release 8 -cp "$PLATFORM" -d build/obj src/ru/diy/bbkrc58/*.java build/gen/ru/diy/bbkrc58/R.java
"$BT/d8" --lib "$PLATFORM" --output build/apk $(find build/obj -name "*.class")
cp build/unaligned.apk build/unsigned.apk
zip -j build/unsigned.apk build/apk/classes.dex > /dev/null
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk

"$BT/apksigner" sign \
    --ks release_keystore/release.jks \
    --ks-key-alias bbk_remote_release \
    --ks-pass "pass:BBKRemote2026!" \
    --key-pass "pass:BBKRemote2026!" \
    --out bbk-rc58.apk build/aligned.apk

cp -f bbk-rc58.apk releases/remote-for-bbk-ma970s-v2.3-release.apk

DEVICE=$(adb devices | awk 'NR>1 && $2=="device" {print $1; exit}')
if [ -n "$DEVICE" ]; then
    adb -s "$DEVICE" uninstall ru.diy.bbkrc58 2>/dev/null || true
    adb -s "$DEVICE" install bbk-rc58.apk
    adb -s "$DEVICE" shell am start -n ru.diy.bbkrc58/.MainActivity
    echo "==> Релизный APK установлен и запущен на $DEVICE"
else
    echo "==> Релизный APK собран: releases/remote-for-bbk-ma970s-v2.3-release.apk"
fi
