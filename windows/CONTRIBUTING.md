# Windows development

The Windows client is separate from the Android implementation; the branch retains the Android history as a reference. The actual Windows project lives in this directory. **Do not add machine control in a cosmetic or image-processing change.**

- `Program.cs` creates the WPF workbench. `Studio` owns controls, local theme preferences, image import and offline preview; `Bed` draws the scaled artwork and workbed and handles zoom/pan.
- `PhotoCore.cs` contains the platform-independent image-processing port from Android `Photo.java`, including transparent pixels composited onto white, aspect-fit, brightness/contrast/gamma and dithering. Contour and hatch are previews, not machine paths.
- `CoreTests.cs` contains ten standalone pure-core checks. The two parity fixture programs and saved comparison outputs illustrate the Android/C# comparison.
- See README.md for building, known limitations and staged roadmap. Keep Windows and Android release tags distinct.
- Provide exact reproduction steps, Windows version, input image type, and acceptable non-private screenshots with any bug report. Do not post passwords, signing files or personal logs.
- Before changing any future machine path, validate the offline model and all safety guards and obtain supervised hardware evidence. This alpha has no transport or laser output.

Licensed GPLv3 (see the repository root LICENSE).
