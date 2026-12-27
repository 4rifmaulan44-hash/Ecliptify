#!/data/user/0/ai.antigem/files/usr/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
PREFIX="${PREFIX:-/usr}"
SDK="${ECLIPTIFY_SDK:-${ANDROID_HOME:-$HOME/.android-sdk}}"
JDK="${ECLIPTIFY_JDK:-${JAVA_HOME:-$PREFIX/lib/jvm/java-17-openjdk}}"
AAPT="${ECLIPTIFY_AAPT:-$SDK/build-tools/30.0.3/aapt}"
AJ="$SDK/platforms/android-30/android.jar"
R8="${ECLIPTIFY_R8:-$SDK/build-tools/30.0.3/lib/d8.jar}"
if [ -z "${ECLIPTIFY_R8:-}" ] && [ -f "$SDK/tools/lib/r8.jar" ]; then R8="$SDK/tools/lib/r8.jar"; fi
SIGNER="$SDK/build-tools/30.0.3/lib/apksigner.jar"
if [ -d /system/lib64 ]; then export LD_LIBRARY_PATH="$PREFIX/lib:/system/lib64"; fi
for f in "$AAPT" "$AJ" "$R8" "$SIGNER" "$JDK/bin/javac"; do test -f "$f" || { echo "Missing: $f"; exit 1; }; done
mkdir -p build/gen build/classes build/dex build/signing
"$AAPT" package -f -m -J build/gen -M AndroidManifest.xml -S res -I "$AJ"
find src build/gen -name '*.java' -print > build/sources.list
"$JDK/bin/javac" -J-Xmx256m -encoding UTF-8 --release 8 -classpath "$AJ" -d build/classes @build/sources.list
find build/classes -name '*.class' -print > build/classes.list
"$JDK/bin/java" -Xmx384m -cp "$R8" com.android.tools.r8.D8 --lib "$AJ" --min-api 24 --output build/dex @build/classes.list
"$AAPT" package -f -M AndroidManifest.xml -S res -I "$AJ" -F build/resources.apk
python3 tools/package_apk.py build/resources.apk build/dex/classes.dex build/aligned.apk
if [ ! -f build/signing/debug.jks ]; then
  "$JDK/bin/keytool" -genkeypair -keystore build/signing/debug.jks -storepass android -keypass android -alias ecliptifydebug -keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=Ecliptify Local Debug' > build/keytool.log 2>&1
  chmod 600 build/signing/debug.jks
fi
"$JDK/bin/java" -Xmx128m -jar "$SIGNER" sign --ks build/signing/debug.jks --ks-key-alias ecliptifydebug --ks-pass pass:android --key-pass pass:android --min-sdk-version 24 --v1-signing-enabled true --v2-signing-enabled true --out build/Ecliptify-debug.apk build/aligned.apk
"$JDK/bin/java" -Xmx128m -jar "$SIGNER" verify --verbose build/Ecliptify-debug.apk > build/signature.txt
cat build/signature.txt
ZIPALIGN="${ECLIPTIFY_ZIPALIGN:-$SDK/build-tools/30.0.3/zipalign}"
if [ -x "$ZIPALIGN" ]; then
  "$ZIPALIGN" -c -v 4 build/Ecliptify-debug.apk > build/zipalign-check.txt
  tail -n 1 build/zipalign-check.txt
fi
"$AAPT" dump badging build/Ecliptify-debug.apk > build/badging.txt
"$AAPT" dump resources build/Ecliptify-debug.apk > build/resource-table.txt
