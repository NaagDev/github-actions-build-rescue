# Android build rescue

A NaagDev technical demonstration under Project Zero to Wealth. This is a standalone sample with no client code or paid engagement.

This baseline lacks a dependency repository for AAPT2. Run `./gradlew clean assembleDebug` with JDK 21, Android SDK 35 and Build Tools 35.0.0 to reproduce the failure. Apply `git apply repair.patch` and retry the same command to test the repair. The evidence directory contains local results only.
