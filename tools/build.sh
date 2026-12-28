#!/bin/bash
# Dark Room APK build: aapt2 (android/res + manifest, app/index.html as asset) -> javac -> d8 -> zipalign -> apksigner.
# Needs: aapt2, javac/java (JDK 17+), zip, zipalign, apksigner, android-34 android.jar (AJ) and r8.jar (R8).
# Key is NOT in the repo: AJ=... R8=... KS=darkroom.keystore KP=password VER=2.6 CODE=13 bash tools/build.sh
set -euo pipefail
cd "$(dirname "$0")/.."
VER=${VER:-dev}; CODE=${CODE:-1}; B=build; rm -rf $B; mkdir -p $B/assets $B/classes $B/dex
cp app/index.html $B/assets/index.html
aapt2 compile --dir android/res -o $B/res.zip
aapt2 link -I "$AJ" --manifest android/AndroidManifest.xml --stable-ids android/ids.txt -A $B/assets \
  --min-sdk-version 24 --target-sdk-version 34 --version-code $CODE --version-name $VER -o $B/unsigned.apk $B/res.zip
javac -nowarn --release 8 -encoding UTF-8 -classpath "$AJ" -d $B/classes $(find android/src -name '*.java') 2>&1 | grep -v "^warning: \[options\]\|^1 warning\|^Note:" || true
[ -f $B/classes/com/halezaee/filmlab/MainActivity.class ] || { echo "javac failed"; exit 1; }
java -cp "$R8" com.android.tools.r8.D8 --release --min-api 24 --lib "$AJ" --output $B/dex $(find $B/classes -name '*.class')
(cd $B/dex && zip -q ../unsigned.apk classes.dex)
zipalign -f -p 4 $B/unsigned.apk $B/aligned.apk
apksigner sign --ks "$KS" --ks-key-alias darkroom --ks-pass "pass:$KP" --key-pass "pass:$KP" --out "$B/DarkRoom-$VER.apk" $B/aligned.apk
rm -rf $B/unsigned.apk $B/aligned.apk $B/*.idsig $B/res.zip $B/classes $B/dex; ls -la $B/DarkRoom-$VER.apk
