# Install WyrmEtch on Android

WyrmEtch is the new name for Dragon Etch. The current beta still displays Dragon Etch; the existing package ID, test links, filenames and signing key are unchanged. Keep your installed app and beta opt-in.

This is a hobby project targeting the Hanboost T1 family (T1 and T1 Pro, with either the 0.5 W or 1.6 W laser module). The current build has been hardware-tested on Daniel's T1 Pro with a 1.6 W module; other combinations need validation. Use Android 8 or later. Start with the offline tools. The controller profile is deliberately restrictive and may refuse your particular machine. Do not change your firmware settings to get past a failed check.

Before installing or switching versions, finish any current job and check that the machine has stopped. Never switch versions to get around an unresolved SD job. Each app has its own pending record.

## Google Play closed beta (recommended for testers)

1. [Join the tester Google Group](https://groups.google.com/g/dragon-etch-beta-testers).
2. Using the same Google account, [opt in to the closed test and install the app](https://play.google.com/apps/testing/uk.kes.dragonetch). If you already joined an internal test, leave that test first.
3. Stay opted in for at least 14 consecutive days, use the app and report any problems via private Play feedback or [GitHub issues](https://github.com/bdragon122/Dragon-Etch/issues).

## Direct APK (alternative)

Installing the GitHub APK does not count as a Google Play test opt-in.

1. Download DragonEtch-0.15.0-rc3.apk from this repository. If you check hashes, compare the APK SHA-256 with [SHA256SUMS](downloads/SHA256SUMS).
2. Open the APK. If Android asks, allow installation from the app you used to open it, then revoke that permission after installation. Leave Play Protect on. Stop if Android reports a security or signature problem.

## First offline test (either install method)

With the engraver disconnected, open Dragon Etch, import your own image or sample.svg, move and rotate it and try Passes → Simulate job. Share your app version, Android version and what worked or didn't. If you have a T1-family engraver, optionally include the model and fitted laser module; feedback from owners of the 0.5 W module is especially welcome. Offline simulation does not establish physical hardware compatibility.

Select the correct module manually. Speeds and powers are material-specific. No preset certifies a setting as safe.

## Before connecting

Only use a suitable enclosure, extraction, wavelength-appropriate protection and compatible material. Follow the manufacturer's instructions. Stay at the machine with the physical cutoff accessible. Wireless stop can fail. An SD job can keep running without the phone.

Join your T1 or T1 Pro's Wi-Fi. Open Device and read the machine report. Check settings and clear the work area. Use Home X/Y and confirm bottom-left only after checking the physical position. If home, direction or travel looks wrong, stop. Check laser-off framing and the SD test before considering engraving. Frame again after changes. The app homes again before engraving.

If a job disconnects, check the actual machine first. Device → Reconnect to SD job checks status without starting another job. Idle alone does not prove completion. Do not clear app data, reinstall, retry or start another job while the outcome is unknown. Only use reset recovery after physically confirming the same machine stopped and was power cycled. Re-home afterwards.

## Updates

The public package is uk.kes.dragonetch. It installs separately from Guard and Alpha. It cannot read their jobs or presets. Future public updates should install over this edition with the same signing key. Do not uninstall to resolve a mismatch. Report it.

Signing certificate SHA-256

    ab15f9312cdbe48e8b3f9ec46302a155a982c500d9413e40d357e3dd68b6825a

## Optional visible framing

Under Passes check the fitted module. In Move, start with a laser-off frame. Visible framing fires the engraving laser for one circuit. Choose 0.5% to 3.0% in 0.1% steps and confirm each pass. The app remembers the last confirmed power for each module separately from engraving settings. This percentage is a controller command. Actual output varies and the beam may be invisible, cause injury or ignite material. Keep the enclosure closed, use suitable laser protection and extraction and stay at the physical cutoff. If control is lost, use the physical cutoff immediately. Do not rely on Wi-Fi to stop the laser.

## Placing artwork

The 0.15.0 public beta uses the tested RC3 package. Dragging changes the preview only. The rectangular frame encloses the rotated artwork. Its lower-left corner gives the displayed X and Y. Reframe after edits. If rotation cannot fit inside the 51 mm area, shrink the artwork first.
