package org.futo.voiceinput.shared.tinyasr

import android.util.Log
import com.imgndragon.tinyasr.TinyAsrException
import com.imgndragon.tinyasr.TinyAsrModels
import com.imgndragon.tinyasr.TinyAsrSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.futo.voiceinput.shared.ggml.InferenceCancelledException
import org.futo.voiceinput.shared.ggml.InvalidModelException
import org.futo.voiceinput.shared.ggml.inferenceContext
import org.futo.voiceinput.shared.types.SpeechEngine
import org.json.JSONArray
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

class TinyAsrEngine private constructor(
    private val models: TinyAsrModels,
) : SpeechEngine {
    private val closed = AtomicBoolean(false)

    @Volatile
    private var cancelRequested = false

    private val packLanguages: List<String> = models.languages

    override suspend fun infer(
        sampleFlow: Flow<FloatArray>,
        prompt: String,
        languages: Array<String>,
        bailLanguages: Array<String>,
        partialResultCallback: (String) -> Unit,
        tier: Int,
    ): String = withContext(inferenceContext) {
        if (closed.get()) throw IllegalStateException("TinyAsrEngine has already been closed, cannot infer")
        cancelRequested = false
        // tinyasr takes exactly one language; app guarantees one when >1 languages are enabled
        // (caps.supportsLanguageDetection = false -> SelectLanguage); pick first supported, else pack first.
        val language = pickLanguage(languages)
        val session = models.openSession(language = language, beam = 0, lowCpu = false)
        val committed = StringBuilder()
        var partial = ""

        fun handle(json: String?) {
            if (json.isNullOrBlank()) return
            val events = JSONArray(json)
            for (i in 0 until events.length()) {
                val e = events.optJSONObject(i) ?: continue
                when (e.optString("type")) {
                    "commit" -> {
                        appendWords(committed, e.optJSONArray("words"))
                        partial = ""
                    }
                    "partial" -> {
                        // join open and tail with a single space so words are not fused at the boundary
                        val open = joinWords(e.optJSONArray("open"))
                        val tail = joinWords(e.optJSONArray("tail"))
                        partial = when {
                            open.isEmpty() -> tail
                            tail.isEmpty() -> open
                            else -> "$open $tail"
                        }
                    }
                    "replace" -> { // only emitted when a tinypar paragraph model is loaded (not bundled)
                        committed.setLength(0)
                        appendWords(committed, e.optJSONArray("words"))
                        partial = ""
                    }
                    "eou" -> { /* end-of-turn hint, no UI effect in v1 */ }
                }
            }
        }
        fun emitPartial() {
            val text = buildString {
                append(committed)
                if (partial.isNotBlank()) {
                    if (isNotEmpty()) append(' ')
                    append(partial)
                }
            }.trim()
            partialResultCallback(text)
        }

        try {
            // prompt is the glossary word list; tinyasr context is a chat/media caption bias (see plan S8 Q3)
            sampleFlow.collect { chunk ->
                if (cancelRequested) throw InferenceCancelledException()
                handle(session.push(chunk))
                emitPartial()
            }
            if (cancelRequested) throw InferenceCancelledException()
            handle(session.finish())
            emitPartial()
            val result = committed.toString().trim()
            if (result.isEmpty()) partial.trim() else result
        } finally {
            session.close()
        }
    }

    override fun cancel() {
        cancelRequested = true
    }

    override suspend fun close() = withContext(inferenceContext) {
        if (closed.compareAndSet(false, true)) {
            models.close()
        }
    }

    private fun pickLanguage(whisperCodes: Array<String>): String {
        val wanted = whisperCodes.map { it.lowercase() }.filter { it.isNotEmpty() }
        for (code in wanted) {
            packLanguages.firstOrNull { it.equals(code, ignoreCase = true) }?.let { return it }
            packLanguages.firstOrNull { it.substringBefore('-').equals(code, ignoreCase = true) }?.let { return it }
        }
        if (wanted.isNotEmpty()) {
            Log.w("TinyAsrEngine", "No pack language for ${wanted.joinToString()} in $packLanguages; using ${packLanguages.firstOrNull()}")
        }
        return packLanguages.firstOrNull()
            ?: throw IllegalStateException("TinyASR model has no languages")
    }

    companion object {
        fun load(asrModel: File, vadModel: File): TinyAsrEngine {
            val models = try {
                TinyAsrModels.loadFile(asrModel, vadModel)
            } catch (e: Throwable) {
                // TinyAsrException for load errors; LinkageError (e.g. UnsatisfiedLinkError) when the
                // arm64-only native libraries can't be loaded on other architectures.
                if (e is TinyAsrException || e is LinkageError) {
                    Log.e("TinyAsrEngine", "Failed to load TinyASR model", e)
                    throw InvalidModelException(false)
                }
                throw e
            }
            return TinyAsrEngine(models)
        }

        private fun joinWords(words: JSONArray?): String {
            if (words == null) return ""
            val sb = StringBuilder()
            for (i in 0 until words.length()) {
                val text = words.optJSONObject(i)?.optString("text", "") ?: continue
                if (text.isEmpty()) continue
                if (sb.isNotEmpty() && !sb.endsWith("\n")) sb.append(' ')
                sb.append(text)
            }
            return sb.toString().trim()
        }

        private fun appendWords(target: StringBuilder, words: JSONArray?) {
            val s = joinWords(words)
            if (s.isEmpty()) return
            if (target.isNotEmpty() && !target.endsWith("\n")) target.append(' ')
            target.append(s)
        }
    }
}