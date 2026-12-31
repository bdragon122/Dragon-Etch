# WyrmEtch 🐉

**A new name, same project.** Dragon Etch is becoming WyrmEtch to avoid confusion with another product. Existing beta builds and screenshots still show the old name. The Android package, tester group, GitHub links and signed APK are unchanged; there is no need to reinstall or rejoin the beta for the rename.

Hi, I'm Daniel. I originally started making WyrmEtch for myself after getting a Hanboost T1 Pro. I wanted an app that let me do a bit more with my little engraver without having to sit at a PC every time I wanted to make something.

It's turned into quite a project! There seems to be quite a bit of interest from other Hanboost owners, so I've decided to make it free and open source rather than keep it to myself.

## What it does

- Connects directly over Wi-Fi, with the Hanboost T1 family as its compatibility target.
- Works with images, traced outlines and combined engraving modes.
- Lets you adjust photos, preview dithering and use crosshatch fills.
- Has material presets, a job preview and an estimated engraving time.
- Includes an offline simulation mode for trying things out without connecting the laser.
- Supports Android phones and tablets, including foldables.

## Hanboost T1 family compatibility

WyrmEtch is intended for the Hanboost T1 family, whether you have the standard T1 or T1 Pro, with either the 0.5 W or 1.6 W laser module. This is the compatibility target, not a claim that every combination has been hardware-tested.

| Engraver | Module | Android RC3 hardware test status |
| --- | --- | --- |
| T1 | 0.5 W | Community validation needed |
| T1 | 1.6 W | Community validation needed |
| T1 Pro | 0.5 W | Community validation needed |
| T1 Pro | 1.6 W | Tested on Daniel's machine |

Select the module actually fitted, not just the model name. Controller revisions, firmware versions and calibration may differ; existing machine checks remain mandatory. Windows, Apple and Embedded are separate development versions and need their own validation. Other engraver families are outside the current scope.

In Design, drag to position artwork, resize with the teal handles and rotate with the orange handle. Unlock the aspect ratio to stretch a design. You can also centre or flip it.

## Getting hold of it

### Google Play closed beta (Android)

If you'd like to help me get WyrmEtch onto Google Play, please use the closed beta:

1. [Join the existing beta testers Google Group](https://groups.google.com/g/dragon-etch-beta-testers).
2. Using the **same Google account**, [opt in to the closed test and install WyrmEtch](https://play.google.com/apps/testing/uk.kes.dragonetch).
3. Please stay opted in for at least 14 consecutive days, try the app and let me know how it goes. If you're already in the internal test, you'll need to leave that test before joining the closed beta.

Even without connecting an engraver, you can help: import artwork, move and rotate it, then open Passes → Simulate job. Let me know what works and what doesn't through private Play feedback or [GitHub issues](https://github.com/bdragon122/Dragon-Etch/issues). Include your app and Android versions, and your engraver model and laser module if applicable. T1 and T1 Pro owners are welcome, especially 0.5 W owners. Offline testing does not confirm hardware compatibility.

### Direct APK (alternative)

The GitHub APK is still free to download, but installing it does not count as a Google Play closed-test opt-in.

[Download the 0.15.0 public beta for Android (currently labelled Dragon Etch)](downloads/DragonEtch-0.15.0-rc3.apk?raw=true) · [Installation and first use](INSTALL.md) · [Release notes](RELEASE.md)

I've tested the 0.15.0 RC3 build on my own T1 Pro with the 1.6 W module. I'm hoping other owners can help test compatibility. Framing defaults to laser off. Optional visible framing uses the engraving laser for one circuit at 0.5% to 3.0%. I haven't tested the 0.5 W module or every firmware version.

![Design with the Sleeping Dragon Leather logo](screenshots/01-Design.jpg)

[Photo](screenshots/02-Photo.jpg) · [Passes](screenshots/03-Passes.jpg) · [Move](screenshots/04-Move.jpg) · [Device](screenshots/05-Device.jpg)

Screenshots are from the earlier 0.14.0 foldable layout. Home confirmation and job recovery have changed since then.

[Build from source](BUILD.md) · [Privacy](PRIVACY.md)

## Helping out

I'm doing this as a hobby, so I really appreciate anyone willing to give it a go, report bugs or suggest improvements. If you spot something odd, please open an [issue](https://github.com/bdragon122/Dragon-Etch/issues) and include your app version, phone or tablet, Android version, engraver model, firmware version and fitted laser module if you know them. Please don't post personal details in public issues.

## A little laser safety

This is still in development, so start with the offline preview before trying a job on the machine. Follow the engraver manufacturer's safety instructions, use suitable eye protection, enclosure and extraction, and never leave a running laser unattended. Keep the physical power cutoff within reach; don't rely on a wireless stop button alone.

## Reading the code

[Start here](CONTRIBUTING.md) to follow an engraving from import to playback, run the tests or work on a feature.

## Licence

WyrmEtch is being released under the [GNU GPL v3](LICENSE). You're welcome to use it, learn from it and share your improvements under the terms of the licence.

Thanks for taking an interest in my little project!

Daniel

