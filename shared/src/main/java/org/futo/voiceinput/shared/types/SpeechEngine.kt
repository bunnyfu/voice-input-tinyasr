package org.futo.voiceinput.shared.types

import kotlinx.coroutines.flow.Flow

/** Common surface for on-device speech engines (ggml/transcribe engines and TinyASR). */
interface SpeechEngine {
    /**
     * sampleFlow: 16 kHz mono FloatArray chunks in [-1, 1].
     * languages: whisper-style codes from Language.toWhisperString(); empty = engine default.
     * Returns the final transcript (trimmed).
     */
    suspend fun infer(
        sampleFlow: Flow<FloatArray>,
        prompt: String,
        languages: Array<String>,
        bailLanguages: Array<String>,
        partialResultCallback: (String) -> Unit,
        tier: Int,
    ): String

    fun cancel()

    suspend fun close()
}