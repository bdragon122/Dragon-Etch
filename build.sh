#!/bin/bash
set -eu
B=${BUILD_TOOLS:-sdk/android-15}
J=${ANDROID_JAR:-sdk/android-35/android.jar}
rm -rf diagclasses dex
rm -f raw.apk aligned.apk
mkdir -p diagclasses dex
java com.sun.tools.javac.Main -source 8 -target 8 -bootclasspath "$J:$B/core-lambda-stubs.jar" -classpath androidsvg.jar -d diagclasses Grip.java Placement.java Engine.java Preset.java Photo.java Main.java Simulation.java SimulatorView.java Head.java LayoutPlan.java Report.java Home.java Artwork.java Motion.java Burn.java Card.java SdTrial.java SdJob.java
"$B/d8" --min-api 26 --lib "$J" --output dex diagclasses/uk/kes/etch/*.class androidsvg.jar
"$B/aapt" package -S res -A assets -f -M AndroidManifest.xml -I "$J" -F raw.apk
zip -jq raw.apk dex/classes.dex
"$B/zipalign" -f 4 raw.apk aligned.apk
if [[ -n "${RELEASE_KEY:-}" ]]; then
  : "${RELEASE_PASS_FILE:?Provide a private password file outside the repository}"
  "$B/apksigner" sign --ks "$RELEASE_KEY" --ks-key-alias dragonetch --ks-pass "file:$RELEASE_PASS_FILE" --out DragonEtch.apk aligned.apk
else
  test -f debug.jks || keytool -genkeypair -keystore debug.jks -alias debug -storepass android -keypass android -keyalg RSA -validity 9000 -dname CN=Prototype
  "$B/apksigner" sign --ks debug.jks --ks-pass pass:android --out DragonEtch.apk aligned.apk
fi
"$B/apksigner" verify --print-certs DragonEtch.apk
