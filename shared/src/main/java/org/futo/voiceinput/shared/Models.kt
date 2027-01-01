package org.futo.voiceinput.shared

import org.futo.voiceinput.shared.types.Language
import org.futo.voiceinput.shared.types.LegacyId
import org.futo.voiceinput.shared.types.ModelBuiltInTinyAsr
import org.futo.voiceinput.shared.types.ModelCapabilities
import org.futo.voiceinput.shared.types.ModelLoader

const val TINYASR_MODEL_ID = "tinyasr-en-ru-uk"

// Must match the language list of the bundled pack (tinyasr-assets/models.json: ["en","ru","uk"]).
val TinyAsrEnRuUkCapabilities = ModelCapabilities(
    supportedLanguages = setOf(Language.English, Language.Russian, Language.Ukrainian),
    // The app resolves the dictation language up front from the active keyboard / device locale
    // (Util.resolveKeyboardLanguage), so engine-level language detection is unnecessary and the
    // in-app language selector is normally skipped.
    supportsLanguageDetection = false,
    supportsPersonalDict = false,
    supportsStreaming = true,
    paramCount = 0,
)

val ALL_MODELS: List<ModelLoader> = listOf(
    // TinyASR (Telegram, Apache-2.0) — bundled in APK assets
    ModelBuiltInTinyAsr(
        id = TINYASR_MODEL_ID,
        legacyId = LegacyId.None,
        name = R.string.tinyasr_en_ru_uk_name,
        tzfAsset = "tinyasr/en-ru-uk.tzf",
        vadAsset = "tinyasr/silero_vad.onnx",
        caps = TinyAsrEnRuUkCapabilities,
    ),
)

private val MODELS_BY_ID = ALL_MODELS.associateBy { it.id }

fun lookupModel(id: String): ModelLoader? = MODELS_BY_ID[id]

val DefaultModelsByLanguage = mapOf(
    null to TINYASR_MODEL_ID,
    Language.English to TINYASR_MODEL_ID,
    Language.Russian to TINYASR_MODEL_ID,
    Language.Ukrainian to TINYASR_MODEL_ID,
)

val DefaultModelOption: Set<String> = DefaultModelsByLanguage.toList().map {
    "${it.first ?: "multi"}:${it.second}"
}.toSet()
