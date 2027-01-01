# Libraries

`vad-release.aar` — WebRTC voice activity detection bindings for Android, from the
[android-vad](https://github.com/abb128/android-vad) fork originally distributed by FUTO in
`gitlab.futo.org/keyboard/android-libs`. Vendored here as a regular file (the upstream
`android-libs` git submodule has been removed from this fork); it is resolved through the
`flatDir { dirs 'libs' }` repository in `settings.gradle`.

The other prebuilt AARs that used to live in this directory (pocketfft, TensorFlow Lite,
Mozc) belonged to the removed ggml/whisper engine and are no longer needed.