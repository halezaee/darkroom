#!/bin/bash
# Dark Room APK build: base APK + app/ files -> zipalign -> apksigner.
# Needs: zip, zipalign, apksigner. Key is NOT in the repo: KS=path/to/darkroom.keystore KP=password VER=2.4 bash tools/build.sh
set -euo pipefail
cd "$(dirname "$0")/.."
VER=${VER:-dev}; B=build; rm -rf $B; mkdir -p $B/assets $B/res
cp tools/base.apk $B/unsigned.apk
cp app/index.html $B/assets/index.html; cp app/AndroidManifest.xml $B/; cp -r app/res/. $B/res/
(cd $B && zip -q -d unsigned.apk 'META-INF/*' && zip -q unsigned.apk AndroidManifest.xml assets/index.html res/mipmap-*/ic_launcher.png)
zipalign -f -p 4 $B/unsigned.apk $B/aligned.apk
apksigner sign --ks "$KS" --ks-key-alias darkroom --ks-pass "pass:$KP" --key-pass "pass:$KP" --out "$B/DarkRoom-$VER.apk" $B/aligned.apk
rm -f $B/unsigned.apk $B/aligned.apk $B/*.idsig; ls -la $B/DarkRoom-$VER.apk
