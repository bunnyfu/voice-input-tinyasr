# FUTO Voice Input — TinyASR Edition (unofficial fork)

> **Unofficial modification.** This repository is an unofficial, TinyASR-only fork of
> [FUTO Voice Input](https://github.com/futo-org/voice-input). It is **not affiliated with or endorsed
> by FUTO**. The app name, package id (`org.futo.voiceinput`) and icon are deliberately unchanged.
> **Note:** although the package id matches the official app, this fork is signed with a different
> signing key, so it is *not* a drop-in update over the official FUTO build — **uninstall the official
> app first**, then install this fork. Updates of this fork install over previous builds of this fork
> (same signing key). The code remains under the
> [FUTO Source First License 1.0](LICENSE.md) — **non-commercial** personal use only. For the official
> application, see the [FUTO Voice Input page](https://voiceinput.futo.org/).

FUTO Voice Input is an application that lets you do speech-to-text on Android, integrating with third party keyboards or apps that use the generic speech-to-text APIs.

This fork replaces the original speech engine with [TinyASR](https://github.com/dkaraush/tinyasr)
(Apache-2.0, by Telegram): a single, fully offline model pack for English, Russian and Ukrainian
bundled inside the APK. The original ggml/whisper/asr4all engine and all downloaded models have been
removed.

## Modifications

This is a **TinyASR-only modified build** of FUTO Voice Input. The original ggml/whisper/asr4all
speech engine and all downloadable models have been **removed**; the app bundles a single TinyASR
model (English/Russian/Ukrainian, fully offline) inside the APK.

- Dictation language now follows the language of the keyboard you were typing on (on Android 12+ the
  last-used keyboard subtype is considered too), falling back to the device locale; the in-app
  language selector only appears when neither matches an enabled language. Your saved language
  settings are untouched, and enabling a single language in settings still skips selection entirely.
- The software has been modified, as required to be disclosed by the FUTO Source First License 1.0.
- Payment functionality (in-app billing / donations) is kept fully intact.
- Distributed for non-commercial personal use only; the original license and copyright notices are
  retained (see `LICENSE.md` and `THIRD_PARTY_NOTICES.md`, both also packaged in the APK under
  `assets/legal/`).

TinyASR is provided by Telegram under the Apache License 2.0; see `THIRD_PARTY_NOTICES.md`.

## Known limitations

- **arm64-v8a only** — the bundled TinyASR JNI libraries ship for arm64 only.
- **English, Russian and Ukrainian only** — the bundled TinyASR model pack does not cover other
  languages (the upstream build used OpenAI Whisper models with many more languages).
- **Language detection is best-effort** — the dictation language is inferred from your keyboard's
  locale (on Android 12+, also the last-used keyboard subtype) or the device locale; when nothing
  matches the languages you enabled, an in-app language selector is shown.
- **No in-app model downloads** — the model pack is bundled in the APK; the build fetches it from
  Hugging Face (see below), the app itself never downloads models.

## Building from source

### Prerequisites

- JDK 17 or newer (verified with JDK 21)
- Android SDK with platform 36 and build-tools 36.0.0 (no NDK needed anymore)
- `curl` and standard shell tools (for the asset fetch script)

### Steps

```bash
git clone <this-repository> && cd voice-input

# 1. Fetch the TinyASR model assets (~40 MB, not committed to git) and verify their checksums
./scripts/fetch-tinyasr-assets.sh

# 2. Point Gradle at your Android SDK (or set ANDROID_HOME instead)
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# 3. Build (no environment variables needed)
./gradlew :app:assembleFDroidRelease
```

The APK lands in `app/build/outputs/apk/fDroid/release/`. If no `keystore.properties` exists in the
repository root, the release build is signed with the debug key — fine for personal installation.
(`VERSION_NAME`/`VERSION_CODE` environment variables are optional overrides; without them the version
is derived from git — the commit count on `master` (falling back to `HEAD`), and the nearest tag,
falling back to the short commit id. On a fresh clone without tags you get a sane positive
versionCode and a `0.0.0-<commit>` style versionName. To pin a release version, set e.g.
`VERSION_NAME=1.1-tinyasr VERSION_CODE=10002`.)

To verify assets and run unit tests:

```bash
./gradlew :shared:verifyTinyAsrAssets :app:testFDroidReleaseUnitTest
```

### Build flavors

There are five build flavors:
* `dev` - for development, includes Play Store billing and all payment methods, auto-update, etc
* `devSameId` - like `dev`, but keeps the same application id (no `.dev` suffix)
* `playStore` - Play Store build, does not include auto-update and only includes Play Store billing
* `standalone` - does not include Play Store billing library, includes auto-update
* `fDroid` - does not include Play Store billing nor auto-update (used by this fork)

`libs/vad-release.aar` (WebRTC VAD bindings) is vendored in the repository and resolved through the
`flatDir` repository in `settings.gradle`; no submodules are required.

## API support

The following APIs are supported:
* `android.speech.action.RECOGNIZE_SPEECH` implicit intent, for apps and some keyboards - this opens the floating window in the center of the screen
* IME with `voice` subtype mode, for keyboards - this opens on the bottom half of the screen in place of the keyboard

Currently this does not support the SpeechRecognizer API, which few apps seem to use. Support for this is planned in the future.

## Keyboard support

Keyboard support is touched on in the Help section of the app. In short, the following keyboards are supported:
* [**FUTO Keyboard**](https://keyboard.futo.org/) which also has Whisper model support built-in; if you want to force it to use the external app you have to disable built-in voice input in its settings
* [**HeliBoard**](https://github.com/Helium314/HeliBoard)
* [**FlorisBoard**](https://github.com/florisboard/florisboard) supports it on newer releases
* [**AnySoftKeyboard**](https://github.com/AnySoftKeyboard/AnySoftKeyboard)
* [**Unexpected Keyboard**](https://github.com/Julow/Unexpected-Keyboard) (v1.23+)
* **AOSP Keyboard** available in LineageOS and others

If you're okay with using proprietary keyboards, the following are supported:
* **Grammarly Keyboard**, which uses the IME
* **Microsoft SwiftKey**, however users have reported issues where text would sometimes not get inserted

Incompatible keyboards:
* **Gboard** - hardcoded to use Google's voice input, does not support third-party options
* **Samsung Keyboard** - hardcoded to only allow either Samsung Voice Input, or Google Voice Input
* **Simple Keyboard** by Raimondas Rimkus - [no voice button](https://github.com/rkkr/simple-keyboard/issues/133)
* **Simple Keyboard** by Simple Mobile Tools - [no voice button](https://github.com/SimpleMobileTools/Simple-Keyboard/issues/201)
* **TypeWise** - no voice button [but suggestion filed in 2019](https://suggestions.typewise.app/suggestions/65517/voice-to-text-dictation)

## Bundled TinyASR assets

The build requires two model assets under `shared/src/main/assets/tinyasr/`. They are **not committed
to git** (`.gitignore`d) — `scripts/fetch-tinyasr-assets.sh` downloads, decompresses and SHA-256
verifies them, and the `verifyTinyAsrAssets` Gradle task re-checks the checksums at build time
(checksums in `shared/build.gradle`):

1. `en-ru-uk.tzf` — TinyASR en/ru/uk model pack, from
   `https://huggingface.co/TelegramMessenger/TinyASR/resolve/main/models/en-ru-uk.tzf.gz`
   - SHA-256: `78ab8bfdf294829dcc804ec9403283bb9ce4e69483ea59812c49ea5934b7ee69`
2. `silero_vad.onnx` — Silero VAD model, from
   `https://huggingface.co/TelegramMessenger/TinyASR/resolve/main/models/silero_vad.onnx.gz`
   - SHA-256: `f6f4407b41e05e277e7f5cfd9b9ae957b1dfe763c6076a934734c0b448e09b31`

The script keeps downloaded `.gz` files in a cache directory between runs
(default `~/.cache/tinyasr-assets`; pass a path as the first argument to override) and reuses assets
that already pass the checksum check.

## License

This code is currently licensed under the [FUTO Source First License 1.0](LICENSE.md)

The bundled TinyASR components (Kotlin wrapper, JNI libraries and model assets) are Apache License
2.0; the bundled Silero VAD model is MIT licensed; see `THIRD_PARTY_NOTICES.md` (full license texts
are shipped under `assets/legal/` in the APK).

## Credits

The microphone icon was taken from [Feather Icons](https://feathericons.com/), an open-source icon pack authored by Cole Bemis.

Thanks to the following projects for making this possible:
* Telegram / [dkaraush](https://github.com/dkaraush) - [TinyASR](https://github.com/dkaraush/tinyasr) speech engine and en/ru/uk model pack (Apache-2.0)
* [imgndragon](https://github.com/imgndragon/tinyasr-android) - TinyASR Android Kotlin wrapper and JNI bridge (Apache-2.0)
* [Silero Team](https://github.com/snakers4/silero-vad) - Silero VAD voice activity detection model (MIT), bundled in the TinyASR model pack (see `THIRD_PARTY_NOTICES.md`)
* Max-Planck-Society - [PocketFFT](https://gitlab.mpcdf.mpg.de/mtr/pocketfft/-/blob/master/LICENSE.md)
* The WebRTC project authors - [WebRTC VAD](https://github.com/abb128/android-vad/blob/main/vad/src/main/jni/webrtc_vad/LICENSE)
* Georgiy Konovalov - [android-vad](https://github.com/abb128/android-vad)
* Upstream FUTO Voice Input authors - the original application this fork is based on
* Other app dependencies, listed in app/build.gradle