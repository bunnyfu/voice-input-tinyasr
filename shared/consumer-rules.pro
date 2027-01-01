-keep class org.futo.voiceinput.shared.ggml.WhisperGGML
-keep class com.imgndragon.tinyasr.** { *; }
-keepclasseswithmembernames class com.imgndragon.tinyasr.TinyAsrNative {
    native <methods>;
}
