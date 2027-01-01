package org.futo.voiceinput.shared.ggml

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.newSingleThreadContext

@OptIn(DelicateCoroutinesApi::class)
val inferenceContext = newSingleThreadContext("whisper-ggml-inference")

class BailLanguageException(val language: String, val samples: FloatArray): Exception()
class InferenceCancelledException : Exception()
class InvalidModelException(val fileError: Boolean) : Exception("The speech model could not be loaded from the given buffer")