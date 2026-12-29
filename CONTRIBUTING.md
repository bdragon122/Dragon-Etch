# Finding your way around Dragon Etch

You can explore the Android app's engraving logic without connecting a laser. Start with [SimulationTest.java](SimulationTest.java) and run `bash test.sh` from the repository root with JDK 21. The script enables Java assertions and stops on the first failure. See [BUILD.md](BUILD.md) for the Android build.

## Follow one job

1. [Main.java](Main.java) builds the tabs and prepares the preview. Search for `new Engine` to see how the controls become input parameters. [Artwork.java](Artwork.java) renders SVGs before tracing. [Photo.java](Photo.java) handles darkness, dithering and greyscale.
2. [Burn.java](Burn.java) checks geometry and the settings for each active pass. [Engine.java](Engine.java) builds paths and sends commands to an `Engine.Sink`. Read `job` first, then follow `shade` for crosshatching. Multi mode runs the fill before the outline.
3. [Simulation.java](Simulation.java) interprets those moves offline. [SdJob.java](SdJob.java) collects them into a file with additional start and finish commands. If you change the commands Engine emits, check both consumers.
4. For a real job, search Main for `homeThenMove`. [Home.java](Home.java) checks the machine profile and [Motion.java](Motion.java) checks the work offset and position. The app returns to the frame corner before uploading.
5. Follow `SdJob.play` through upload, readback, the second preflight and the playback request. The phone saves the filename before asking the controller to start. Reconnecting monitors that job. Sending Run again could engrave the same design twice.

## Three details worth knowing

- **Coordinates.** [Grip.java](Grip.java) handles rotation and resizing in preview coordinates. Its frame method converts to [Placement.java](Placement.java) bed coordinates. See GripTest, PlacementTest and PreflightTest for regression cases. The preview uses a 55 mm square. The maximum artwork side is 51 mm. A centred 35 mm square therefore spans 10 to 45 mm on both axes. The top row corresponds to high machine Y. See [Head.java](Head.java) for the reverse conversion.
- **Power.** A raster darkness of 255 means black. The chosen black power sets its output. With the expected controller scale of 1000, 70% becomes S700. Visible framing has a separate control where 1% already maps to S10. Multiplying it by ten again would request 10%.
- **Playback.** A T1 Pro can report Idle while the SD percentage advances. A single sample can also be stale. Read `Playback.observe` alongside [SdIdleTest.java](SdIdleTest.java) before changing how the app decides that a job has started or ended.

## Where to test a change

| Area | Tests to read first |
| --- | --- |
| Raster travel and outlines | [TravelTest](TravelTest.java), [FinishTest](FinishTest.java) |
| Photo processing | [PhotoDitherTest](PhotoDitherTest.java), [PhotoRangeTest](PhotoRangeTest.java) |
| Layout and position display | [LayoutTest](LayoutTest.java), [HeadTest](HeadTest.java) |
| Framing and motion | [MotionFrameTest](MotionFrameTest.java), [MotionTest](MotionTest.java) |
| SD recovery | [SdGuardTest](SdGuardTest.java), [SdStatusTest](SdStatusTest.java), [BurnTest](BurnTest.java) |

For a bug fix, add a test that reproduces the issue. In your pull request, describe what changed and distinguish simulated results from hardware observations. For hardware reports include the module and firmware if known. Remove personal details from logs. Keep signing keys and passwords out of commits. See [INSTALL.md](INSTALL.md) before using a machine.
