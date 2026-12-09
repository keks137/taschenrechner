#!/bin/bash
set -xe

APP=androtest
SDK="$HOME/android_sdk"
PLATFORM="$SDK/platforms/android-29"
BUILD_TOOLS="$SDK/build-tools/37.0.0-rc2/"
KOTLIN_STDLIB=/usr/share/kotlin/lib/kotlin-stdlib.jar

# Clean previous build
rm -rf classes compiled_res dex
rm -f classes.jar base.apk unaligned-app.apk app.apk

mkdir -p classes compiled_res dex

# Compile Java
time javac \
    -d classes \
    -cp "$PLATFORM/android.jar" \
    src/creals/*.java src/calculator2/*.java 

# Compile Kotlin
time kotlinc src/*.kt \
    -cp "$PLATFORM/android.jar:classes" \
    -d classes

# Create JAR from compiled classes
jar cf classes.jar -C classes .

# Compile resources
for f in res/mipmap-*/*.png; do
    "$BUILD_TOOLS/aapt2" compile "$f" -o compiled_res/
done

# Convert to DEX
time "$BUILD_TOOLS/d8" \
    --lib "$PLATFORM/android.jar" \
    --min-api 29 \
    --output dex/ \
    classes.jar \
    "$KOTLIN_STDLIB"

# Package APK
"$BUILD_TOOLS/aapt2" link -o base.apk \
    --manifest AndroidManifest.xml \
    -I "$PLATFORM/android.jar" \
    --min-sdk-version 29 \
    -R compiled_res/*.flat

cp base.apk unaligned-app.apk

# Add all generated DEX files
zip -uj unaligned-app.apk dex/*.dex

# Align
"$BUILD_TOOLS/zipalign" -f 4 unaligned-app.apk app.apk

# Sign
"$BUILD_TOOLS/apksigner" sign \
    --ks debug.keystore \
    --ks-pass pass:android \
    app.apk

echo "Built successfully: app.apk"
