# Third-Party Notices

This modified build of FUTO Voice Input bundles additional software and model assets.

## TinyASR speech engine

- **TinyASR core engine** — Copyright Telegram Messenger LLP / dkaraush,
  [dkaraush/tinyasr](https://github.com/dkaraush/tinyasr) — Apache License 2.0
- **TinyASR model weights (en-ru-uk.tzf) + Silero VAD (silero_vad.onnx)** — TelegramMessenger/TinyASR
  on Hugging Face — Apache License 2.0
- **tinyasr-android Kotlin wrapper & JNI bridge** — imgndragon,
  [imgndragon/tinyasr-android](https://github.com/imgndragon/tinyasr-android) — Apache License 2.0
  (bundled verbatim as `libtinyasr.so` / `libtinyasr_jni.so` and `TinyAsr.kt` / `TinyAsrNative.kt` in
  `shared/src/main/`)

Apache License 2.0 text: https://www.apache.org/licenses/LICENSE-2.0

## Everything else

All other components retain their original licenses as listed in
`app/src/main/assets/license-list.html` and `LICENSE.md`.