# Dragon Etch for Windows — 0.1.1 offline alpha

**Private development preview, not a machine controller.** No network, serial, motion, laser output, SD operations or machine-ready G-code are implemented. The Android beta remains separate and unchanged. The future hardware compatibility target is the whole Hanboost T1 family: T1 and T1 Pro with either 0.5 W or 1.6 W laser modules. No hardware combinations are validated in this offline Windows alpha.

This is a native C# / WPF workbench, designed around resizable desktop panels rather than the Android tabs. It uses the original GPL-3.0 Dragon Etch photo algorithms (Photo.java) for transparent-image luma, size fitting, tonal controls and Jarvis, Floyd–Steinberg, Stucki, threshold and greyscale processing. Outline and crosshatch are visual approximations, not machine-path parity.

## Try on Windows
- Portable x64 ZIP: extract it to a normal folder and double-click `DragonEtch.Windows.exe`. The .NET desktop runtime is bundled, so no SDK or installation is required. This is an unsigned development preview, not the public Android release.
- Source ZIP: extract it and double-click `build.cmd`. It builds with an installed .NET SDK or tries the Windows .NET Framework C# compiler if available. For the SDK route install [.NET 10 SDK](https://dotnet.microsoft.com/download/dotnet/10.0), then run `dotnet run --project DragonEtch.Windows.csproj` from the extracted folder. For the Framework route launch `out\DragonEtch.Windows.exe` after the build succeeds.
- Import a PNG/JPG/BMP with Ctrl+O or drag and drop one image. The built-in Demo is always available.
- Adjust artwork size, image conversion, threshold, sharpness and preview mode. Splitters resize the columns. Use the Dark mode / Light mode toolbar button to switch themes; the selected theme is saved locally. The default is light. Scroll to zoom, right-drag to pan, Fit view resets.
- Preview frame draws a boundary; Simulate job is only a visual preview, and Escape clears it. Neither communicates with hardware.

## Status and test boundaries
Compiled for Windows x64 with Microsoft .NET 10 SDK (10.0.405) from Linux. All ten core checks passed; 18 image-transform comparison fixtures matched the Android Java implementation exactly. The executable is a Windows GUI PE file. The WPF graphical UI cannot run on this Linux environment, so first launch and visual inspection on a real Windows computer are still outstanding. The accompanying layout image is a concept preview, not a screenshot. No hardware functionality is enabled.

## Port roadmap
1. Validate offline desktop layout, image processing parity and import responsiveness on real Windows; add SVG raster import with appropriate license and resource bounds.
2. Match Android contour and crosshatch previews using captured fixtures; implement exact job estimates and local presets, without any hardware output.
3. Isolate machine transport from pure job preparation. Port only the released Android safety checks, including verified per-device home/calibration, explicit SD-running evidence, persistent unknown-state recovery, and no automatic restart. Use simulators first and require supervised hardware testing for each supported controller and module. Never rely on a wireless stop alone.
4. Stable signed Windows distribution, separate from Android release workflow.

License: GPL v3. Original upstream: https://github.com/bdragon122/Dragon-Etch (0.14.4 beta 2).
