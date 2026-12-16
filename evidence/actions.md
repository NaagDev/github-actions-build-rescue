# GitHub Actions verification

Independent technical demonstration for NaagDev. No client project or production signing material was used. Both manual runs used GitHub-hosted Ubuntu 24.04. Times are UTC on 16 December 2026. The excerpts omit temporary paths and unrelated output.

## [Run 49893252592](https://github.com/NaagDev/github-actions-build-rescue/actions/runs/49893252592) · Failure

[Job 153759665553](https://github.com/NaagDev/github-actions-build-rescue/actions/runs/49893252592/job/153759665553) ran from 20:09:15 to 20:09:19 on commit `70604bee95f5752a9bf6a5e78cbb085b7a93276f`.

```text
sdkmanager: command not found
Process completed with exit code 127.
```

The SDK setup step could not resolve the bare command. Gradle, signature verification and artifact upload were skipped.

## [Run 49893393513](https://github.com/NaagDev/github-actions-build-rescue/actions/runs/49893393513) · Success

[Job 153760139562](https://github.com/NaagDev/github-actions-build-rescue/actions/runs/49893393513/job/153760139562) ran from 20:09:54 to 20:11:10 on commit `a2906eaf8ad5c544137a54bfb026073443ee57eb`.

SDK setup passed after switching to SDK path detection and checking installed packages. The regression check temporarily removed the dependency repository declaration and required this Gradle failure.

```text
Cannot resolve external dependency com.android.tools.build:aapt2:8.8.2-12006047 because no repositories are defined.
Baseline Gradle exit code 1
```

The job applied [repair.patch](../repair.patch), checked for an unchanged settings file relative to the fixed commit and repeated the same clean build.

```text
BUILD SUCCESSFUL in 12s
33 actionable tasks: 33 executed
Verified using v2 scheme (APK Signature Scheme v2): true
Number of signers: 1
```

## Download verification

[rescue-debug artifact](https://github.com/NaagDev/github-actions-build-rescue/actions/runs/49893393513/artifacts/17044453443) · 3,536 bytes compressed · GitHub reported expiry on 17 December 2026 at 20:11:06 UTC. Access requires repository permission. The hashes below remain useful for comparing retained copies.

| SHA-256 input | Digest |
| --- | --- |
| GitHub artifact ZIP | `1b2d6c5e0397b78c4347155b4ad9c2a6926236fc23a808cfdc7bd3439e5535a2` |
| build-rescue-debug.apk | `920f8c8328acf5e3d834266a3f0bf7d5ba11d4253544ae139c70b74aa2123d05` |
| Android Debug certificate | `5fa8afadd86c926bc64609866b240d41c2944eb0c8b45073985cb4b3810f15a2` |

After download, the ZIP matched GitHub's artifact digest. The extracted APK matched the runner's file hash. Android Build Tools 35.0.0 independently verified one v2 signer with the certificate digest above. The APK passed `zipalign -c 4`. Manifest inspection confirmed package `dev.naag.rescue`, minimum API 24, target API 35 and launcher `dev.naag.rescue.MainActivity`.

The [local signature log](signature.txt) belongs to a separate local build with its own debug key. Use these Actions fingerprints for the downloaded artifact.

## Physical Android test

**Passed on one physical Android phone, as reported by the tester.** The tester downloaded the artifact directly from [run 49893393513](https://github.com/NaagDev/github-actions-build-rescue/actions/runs/49893393513), extracted `build-rescue-debug.apk`, transferred it to the phone, installed it and successfully opened Build Rescue.

The tester performed this check manually after the workflow finished. The hashes above identify the independently checked download. No separate checksum was recorded on the phone. This test covered initial launch on one device. Extended runtime stability, compatibility across devices and production signing were outside its scope.

### Screenshot review

The tester supplied these three crops from the manual test. They exclude unrelated folders, other applications and phone status information. The full-screen originals remain outside the repository.

| Stage | Screenshot | Observation |
| --- | --- | --- |
| Extraction | ![APK filename](screenshots/01-apk.png) | File Explorer lists `build-rescue-debug.apk`. |
| Installation | ![Build Rescue launcher icon](screenshots/02-launcher.png) | The Android launcher shows an icon with the shortened label “Build Res…”, consistent with the [application label](../src/main/AndroidManifest.xml). |
| First launch | ![NaagDev Build Rescue technical demo](screenshots/03-launch.png) | The open app displays “NaagDev”, “Build Rescue” and “Technical demo” in centered green text matching [MainActivity](../src/main/java/dev/naag/rescue/MainActivity.java). |

The screenshots support the tester’s account of installation and launch. The workflow record and downloaded file checks establish artifact integrity. The screenshots alone cannot identify the exact bytes installed on the phone.
