#!/bin/bash
# Dark Room APK build: aapt2 (android/ res + manifest, app/index.html as asset) + prebuilt classes.dex -> zipalign -> apksigner.
# Needs: aapt2, zip, zipalign, apksigner, an android-34 android.jar (AJ=...).
# Key is NOT in the repo: AJ=/path/android.jar KS=darkroom.keystore KP=password VER=2.5 CODE=12 bash tools/build.sh
set -euo pipefail
cd "$(dirname "$0")/.."
VER=${VER:-dev}; CODE=${CODE:-1}; B=build; rm -rf $B; mkdir -p $B/assets
cp app/index.html $B/assets/index.html
aapt2 compile --dir android/res -o $B/res.zip
aapt2 link -I "$AJ" --manifest android/AndroidManifest.xml --stable-ids android/ids.txt -A $B/assets \
  --min-sdk-version 24 --target-sdk-version 34 --version-code $CODE --version-name $VER -o $B/unsigned.apk $B/res.zip
cp tools/classes.dex $B/ && (cd $B && zip -q unsigned.apk classes.dex)
zipalign -f -p 4 $B/unsigned.apk $B/aligned.apk
apksigner sign --ks "$KS" --ks-key-alias darkroom --ks-pass "pass:$KP" --key-pass "pass:$KP" --out "$B/DarkRoom-$VER.apk" $B/aligned.apk
rm -f $B/unsigned.apk $B/aligned.apk $B/*.idsig $B/res.zip $B/classes.dex; ls -la $B/DarkRoom-$VER.apk
