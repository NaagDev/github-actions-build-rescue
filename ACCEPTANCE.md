# Technical acceptance · Android build rescue

**Passed for the demonstration scope.** The repaired GitHub Actions job built a debug APK and verified its signature. The tester then installed the artifact on one physical Android phone and launched the app successfully.

This is an independent NaagDev technical demonstration under Project Zero to Wealth. It contains no paid client work.

## Workflow evidence

| GitHub Actions run | Commit | Job time | Result |
| --- | --- | --- | --- |
| [49893252592](https://github.com/NaagDev/github-actions-build-rescue/actions/runs/49893252592) | [`70604bee95f5752a9bf6a5e78cbb085b7a93276f`](https://github.com/NaagDev/github-actions-build-rescue/commit/70604bee95f5752a9bf6a5e78cbb085b7a93276f) | 4 s | SDK setup failed with exit 127. |
| [49893393513](https://github.com/NaagDev/github-actions-build-rescue/actions/runs/49893393513) | [`a2906eaf8ad5c544137a54bfb026073443ee57eb`](https://github.com/NaagDev/github-actions-build-rescue/commit/a2906eaf8ad5c544137a54bfb026073443ee57eb) | 76 s | All 33 build tasks completed and the verified APK was uploaded. |

The original runner could not find `sdkmanager`. The fix checks installed SDK packages and uses an explicit tool path when necessary. The first run stopped before Gradle started. In the second run, a regression check reproduced the missing AAPT2 repository error with exit 1. Restoring Google Maven in the project dependency repositories allowed the same clean build to pass.

## APK and device results

| Check | Evidence and scope |
| --- | --- |
| Artifact integrity | The downloaded ZIP matched GitHub’s digest. The extracted APK matched the runner’s SHA-256. |
| Signature and alignment | Android Build Tools verified one Android Debug signer using APK Signature Scheme v2. The APK passed four-byte alignment verification. |
| Physical installation | The tester downloaded the successful run’s artifact, extracted `build-rescue-debug.apk`, transferred it to an Android phone and installed it successfully. |
| Application launch | The tester confirmed that the installed application opened on that phone. |

[APK checksums, certificate fingerprint and manual test record](evidence/actions.md)

The device result comes from the tester’s report and [review of three screenshots](evidence/actions.md#screenshot-review) showing the extracted APK, launcher entry and open app. The test did not assess extended runtime stability, production signing or compatibility across a range of devices.

## Repository and financial review

The repository was private at review. The workflow runs manually, requests read-only repository contents, disables checkout credential persistence and pins actions to commit hashes. The tracked-file review found no signing keystores or common credential patterns. Pattern checks provide limited assurance.

Two Ubuntu jobs used 80 seconds of observed job time. The organization billing API returned HTTP 403. **The GitHub billing dashboard check remains open** for actual metered usage and any charges. Job duration alone cannot establish cost.
