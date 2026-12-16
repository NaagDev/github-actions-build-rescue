# Android build rescue · SDK setup and AAPT2 resolution

An independent technical demonstration by [NaagDev](https://github.com/NaagDev), part of Project Zero to Wealth. We created this single-activity Android app for the demonstration. It contains no client code or third-party runtime dependencies and represents no previous paid client work.

**Physical Android test passed.** The tester installed the debug APK from the repaired run on one Android phone and opened the app successfully. See the [technical acceptance report](ACCEPTANCE.md) and [three device test screenshots](evidence/actions.md#screenshot-review).

## What failed on GitHub Actions

| Run | Result | Evidence |
| --- | --- | --- |
| [First run](https://github.com/NaagDev/github-actions-build-rescue/actions/runs/49893252592) · [70604be](https://github.com/NaagDev/github-actions-build-rescue/commit/70604bee95f5752a9bf6a5e78cbb085b7a93276f) | Failed | SDK setup exited 127 before Gradle started. |
| [Repaired run](https://github.com/NaagDev/github-actions-build-rescue/actions/runs/49893393513) · [a2906ea](https://github.com/NaagDev/github-actions-build-rescue/commit/a2906eaf8ad5c544137a54bfb026073443ee57eb) | Passed | The job confirmed the expected AAPT2 failure, restored the repository declaration, built and verified the debug APK. |

[Runner evidence and APK fingerprints](evidence/actions.md) · [Review the changes](https://github.com/NaagDev/github-actions-build-rescue/compare/70604be...a2906ea)

GitHub limits log and artifact retention. The [saved excerpts](evidence/actions.md) and [local reproduction steps](#reproduce-on-linux) remain useful after downloads expire.

### 1. The shell could not find sdkmanager

The original workflow invoked `sdkmanager` by name. The runner reported `sdkmanager: command not found`. This tells us the shell could not resolve the command. It does not prove the SDK was missing.

The [repaired workflow](.github/workflows/android.yml) locates the SDK using `ANDROID_HOME`, then `ANDROID_SDK_ROOT`, with a Linux runner fallback. It uses the installed platform and signing tools when present. If required packages are missing, it invokes `"$sdk/cmdline-tools/latest/bin/sdkmanager"` directly. On other machines, check that path and install Android command-line tools if needed.

### 2. Gradle had no project repository for AAPT2

The first run stopped too early to reach this issue. The second run reproduced it deliberately in a temporary checkout before building the repaired app.

Gradle loaded the Android application plugin, then failed during `:processDebugResources`.

```text
Cannot resolve external dependency com.android.tools.build:aapt2:8.8.2-12006047 because no repositories are defined.
```

The Android Gradle Plugin uses AAPT2 to compile and link resources. Its tool dependency needs a project dependency repository. The existing `pluginManagement` block only told Gradle where to find plugins. Even an app with no library dependencies can encounter this failure.

[One-line repair](repair.patch) in [settings.gradle](settings.gradle)

```diff
 rootProject.name = 'build-rescue'
+dependencyResolutionManagement { repositories { google() } }
```

This makes Google's Maven repository available for AAPT2. Keep the plugin repositories. In an existing project, add `google()` inside its existing dependency repositories block and retain other required sources.

## Reproduce on Linux

Use a fresh copy, Git, Bash, JDK 21 and Android SDK Command-Line Tools (latest) with `ANDROID_HOME` set. Install platform 35, platform-tools and Build Tools 35.0.0. The checked-in wrapper downloads Gradle 8.10.2 and checks its SHA-256. The build uses Android Gradle Plugin 8.8.2. Allow network access to Gradle, Google Maven and Maven Central.

```bash
"$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" 'platforms;android-35' 'platform-tools' 'build-tools;35.0.0'
chmod +x gradlew
./gradlew --version
git apply -R repair.patch
./gradlew clean assembleDebug
```

Expect exit 1 and the exact dependency error above. Run the next block separately to restore the original checkout and verify the output.

```bash
git apply repair.patch
./gradlew clean assembleDebug && bash verify.sh
```

| Local check | Observed result |
| --- | --- |
| [Before](evidence/broken.txt) | Exit 1 at resource processing |
| [After](evidence/repaired.txt) | Exit 0, 33 tasks executed |
| [APK verification](evidence/signature.txt) | Exit 0, one Android Debug signer, APK Signature Scheme v2 |

The APK is at `build/outputs/apk/debug/build-rescue-debug.apk`. Each fresh machine can generate a different debug key and file digest. Compare the SHA-256 to the log from the **same build**. A valid debug signature confirms integrity and does not establish publisher identity. Never distribute a debug key or use it for releases.

## Physical device evidence

| Extracted APK | Android launcher | First launch |
| :---: | :---: | :---: |
| ![build-rescue-debug.apk](evidence/screenshots/01-apk.png) | ![Build Rescue icon](evidence/screenshots/02-launcher.png) | ![NaagDev Build Rescue technical demo](evidence/screenshots/03-launch.png) |

## Repeat the device check

The tester transferred the extracted APK to a phone and installed it manually. To repeat the check with ADB on an Android 7.0 or newer test device, run the following from the project root after building. Confirm the app opens and displays the NaagDev Build Rescue message. This check covers installation and initial launch on one phone. We did not test extended runtime stability, production signing or Google Play deployment.

```bash
adb install build/outputs/apk/debug/build-rescue-debug.apk
adb shell am start -n dev.naag.rescue/.MainActivity
```

## Run the GitHub Actions demonstration

The [workflow](.github/workflows/android.yml) runs manually and needs no custom secrets. Use a repository with Actions enabled and free usage available. Confirm paid usage is blocked before testing.

1. Choose **Actions → Android build rescue → Run workflow** on the default branch.
2. Open **Confirm the missing AAPT2 repository failure**. The step removes the repair locally, requires exit 1 and checks the specific missing-repository message. An unrelated failure stops the job. The step restores the patch and checks that settings match the commit.
3. Confirm **Build debug APK** and **Verify APK** both pass. Download **rescue-debug** within one day. After expiration, run the workflow again for a new artifact.
4. Extract the APK and run `sha256sum build-rescue-debug.apk` and `"$ANDROID_HOME/build-tools/35.0.0/apksigner" verify --verbose --print-certs build-rescue-debug.apk`. Compare the file and certificate hashes to that run's verification step.

## Troubleshoot a similar failure

| First useful error | Check next |
| --- | --- |
| Task not found | Run `./gradlew tasks --all`. Check the module path, flavors and variant spelling. |
| Plugin not found | Check plugin version and `pluginManagement.repositories`. |
| No repositories are defined | Identify the missing coordinate and inspect `dependencyResolutionManagement.repositories` and project overrides. |
| Could not find an artifact in listed locations | Check versions, repository filters and the listed URLs. |
| Timeout or TLS failure | Check runner network, proxy and trust configuration. Keep certificate verification enabled. |

Use the same wrapper and JDK on both machines. Re-run the failing task with `--stacktrace` if needed. Change one variable at a time. Share only the failing task, relevant error lines, versions and a minimal example. Remove usernames, internal URLs, credentials and signing material first.

[Gradle repository guidance](https://docs.gradle.org/current/userguide/centralizing_repositories.html) · [AAPT2](https://developer.android.com/tools/aapt2) · [apksigner](https://developer.android.com/tools/apksigner)
