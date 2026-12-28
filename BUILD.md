# Building the Android beta

Run from the repository root on Linux with JDK 21, zip, Android SDK Platform 35 and Android Build Tools 35.0.0. Point ANDROID_HOME at your SDK.

```bash
export ANDROID_JAR="$ANDROID_HOME/platforms/android-35/android.jar"
export BUILD_TOOLS="$ANDROID_HOME/build-tools/35.0.0"
bash test.sh
bash build.sh
```

The tests simulate the controller. No laser is required. DragonEtch.apk is locally debug-signed by default. It cannot update the official signed package. For a separate test install change the manifest package only, keeping the activity name fully qualified.

For owner builds set RELEASE_KEY and RELEASE_PASS_FILE to absolute paths outside this repository before running build.sh. Use alias dragonetch. Keep signing credentials, passwords and backups private. Verify the signing certificate, app ID, version code and APK hash for each release. Increase the version code before publishing an update.

The bundled AndroidSVG 1.4 dependency is under Apache 2.0. See assets/LICENSE.txt and assets/NOTICE.txt. The separate Android SDK is not included.
