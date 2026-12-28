# Dragon Etch 0.14.4 beta 2

My first public Android beta for Hanboost T1 Pro owners. Try importing artwork and simulating a job before connecting. I'd especially like feedback about different firmware versions, phones, tablets and foldables.

- Image, Vector and Multi with optional crosshatch fill and inset outlines
- Photo dithering, greyscale and a calibration strip
- Local material presets and a motion time estimate
- Session home checks, laser-off framing, SD readback and reconnect
- Recognition of increasing SD progress while the controller reports Idle

The public build has a dedicated app ID and release certificate. Experimental visible framing is optional. Select 0.5% to 3.0% in 0.1% steps under Move and confirm one circuit. The app disarms the option after each request. Only 1% was reported to work well on the original 1.6 W setup. The new range is untested on hardware. The predecessor was tested on one 1.6 W T1 Pro. This signed beta passed 20 automated suites with simulated controllers. It has not yet been tested on hardware. The 0.5 W module and other owners' configurations still need validation.

SVG files are rendered before tracing. The maximum artwork side is 51 mm. The motion estimate excludes homing, upload and acceleration. Always supervise the machine. See INSTALL.md for setup, safety and recovery.

Please open an issue with the app version, Android version, device and module. Review anything copied from a machine report before posting. No automatic diagnostic upload is included.
