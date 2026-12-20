package com.neurostyle.app.model

/** Какой стиль показать после перезапуска. */
enum class NeuroProvider {
    DEEPSEEK, OPENAI, ANTHROPIC, GOOGLE, GROQ, CUSTOM
}

data class StyleDef(
    val name: String,
    val accent: Long,   // ARGB
    val bg: Long,       // ARGB
    val hasOwnApp: Boolean
)

object BrandCatalog {
    val DEEPSEEK  = StyleDef("DeepSeek",  0xFF00D4FF.toLong(), 0xFF0A0F14.toLong(), true)
    val OPENAI    = StyleDef("OpenAI",    0xFFFFFFFF.toLong(), 0xFF000000.toLong(), true)
    val ANTHROPIC = StyleDef("Claude",    0xFFD97706.toLong(), 0xFF140D06.toLong(), true)
    val GOOGLE    = StyleDef("Google AI", 0xFF4285F4.toLong(), 0xFF121212.toLong(), true)
    val GROQ      = StyleDef("Groq",      0xFFFFB020.toLong(), 0xFF0D1117.toLong(), false)
    val DEFAULT_CUSTOM = StyleDef("MyNeuro", 0xFF7C3AED.toLong(), 0xFF15101C.toLong(), false)

    fun forProvider(p: NeuroProvider, customJson: String?): StyleDef = when (p) {
        NeuroProvider.DEEPSEEK  -> DEEPSEEK
        NeuroProvider.OPENAI    -> OPENAI
        NeuroProvider.ANTHROPIC -> ANTHROPIC
        NeuroProvider.GOOGLE    -> GOOGLE
        NeuroProvider.GROQ      -> GROQ
        NeuroProvider.CUSTOM    -> parseCustom(customJson) ?: DEFAULT_CUSTOM
    }

    /** Формат хранения: name|0xAARRGGBB|0xAARRGGBB (без JSON-парсера). */
    fun parseCustom(json: String?): StyleDef? {
        if (json.isNullOrBlank()) return null
        return try {
            val parts = json.split("|")
            if (parts.size == 3) StyleDef(
                name = parts[0].ifBlank { "MyNeuro" },
                accent = parts[1].toLongOrNull() ?: 0xFF7C3AED.toLong(),
                bg = parts[2].toLongOrNull() ?: 0xFF15101C.toLong(),
                hasOwnApp = false
            ) else null
        } catch (_: Exception) { null }
    }
}

/** Детектор: по префиксу ключа решает, что за нейросеть. */
object KeyDetector {
    fun detect(rawKey: String): NeuroProvider? {
        val key = rawKey.trim()
        if (key.length < 8) return null
        return when {
            key.startsWith("sk-ant-") -> NeuroProvider.ANTHROPIC
            key.startsWith("AIza")    -> NeuroProvider.GOOGLE
            key.startsWith("gsk_")    -> NeuroProvider.GROQ   // своего стиля нет -> выбор
            key.startsWith("sk-")     -> null                  // DeepSeek vs OpenAI неразличимы
            else                      -> null                  // неизвестная нейронка -> свой стиль
        }
    }

    /** Формат `sk-` одинаков у DeepSeek и OpenAI — пусть выбирает человек. */
    fun isAmbiguous(rawKey: String): Boolean =
        rawKey.trim().startsWith("sk-") && rawKey.trim().length >= 8
}
