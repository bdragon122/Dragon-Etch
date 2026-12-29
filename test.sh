#!/bin/bash
set -eu
mkdir -p test
java com.sun.tools.javac.Main -d test Simulation*.java TravelTest.java Photo*.java FinishTest.java Head*.java Layout*.java Sd*.java Burn*.java Motion*.java Home*.java Report*.java Card*.java PlacementTest.java PreflightTest.java GripTest.java Grip.java Placement.java Engine.java Preset*.java Test.java
for suite in PreflightTest GripTest PlacementTest SdIdleTest SdStatusTest MotionFrameTest SdGuardTest PresetTest PhotoDitherTest PhotoRangeTest SimulationTest TravelTest PhotoTest FinishTest HeadTest LayoutTest Test ReportTest HomeTest MotionTest CardTest SdTrialTest BurnTest; do
  java -ea -cp test "uk.kes.etch.$suite"
done
