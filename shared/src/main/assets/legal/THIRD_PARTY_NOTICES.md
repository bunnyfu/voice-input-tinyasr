# Third-Party Notices

This modified build of FUTO Voice Input bundles additional software and model assets.

## TinyASR speech engine

- **TinyASR core engine** — Copyright Telegram Messenger LLP / dkaraush,
  [dkaraush/tinyasr](https://github.com/dkaraush/tinyasr) — Apache License 2.0
- **TinyASR model weights (en-ru-uk.tzf)** — TelegramMessenger/TinyASR
  on Hugging Face — Apache License 2.0
- **tinyasr-android Kotlin wrapper & JNI bridge** — imgndragon,
  [imgndragon/tinyasr-android](https://github.com/imgndragon/tinyasr-android) — Apache License 2.0
  (bundled verbatim as `libtinyasr.so` / `libtinyasr_jni.so` and `TinyAsr.kt` / `TinyAsrNative.kt` in
  `shared/src/main/`)
- **Silero VAD (silero_vad.onnx)** — Copyright (c) 2020-present Silero Team,
  [snakers4/silero-vad](https://github.com/snakers4/silero-vad) — MIT License
  (distributed as part of the TelegramMessenger/TinyASR model pack on Hugging Face;
  the standalone upstream project is MIT licensed, not Apache-2.0)

## Full license texts

The complete license texts for the components above are shipped alongside this file:

- `APACHE-2.0.txt` — Apache License 2.0 (TinyASR core engine, model weights, tinyasr-android wrapper)
- `SILERO-MIT.txt` — MIT License (Silero VAD)

In this repository they live in `shared/src/main/assets/legal/` and are packaged into the APK under
`assets/legal/`, next to this notice and `LICENSE.md`.

## Everything else

All other components retain their original licenses as listed in
`app/src/main/assets/license-list.html` and `LICENSE.md`.