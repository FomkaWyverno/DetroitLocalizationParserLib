package ua.wyverno.detroit.localization.parser.spreadsheet

import ua.wyverno.detroit.localization.KeyLocalization

/**
 * Localization key builder
 *
 * @param source - джерело, де знаходиться ключ, якщо це таблиця буде назва аркуша, де знаходиться цей ключ
 * @property containerId
 * @property key
 * @property actor роль актора
 * @property originalText оригінальний текст
 * @property formattedText форматований текст
 * @property context контекст
 * @property timing таймінг ключа
 * @property voice якщо це ключ діалогу посилання на оригінальне аудіо
 * @property dub якщо це ключ діалогу посилання на аудіо дубляжу
 * @property noteDub якщо це ключ діалогу це примітка до дубляжу, якщо щось не так
 * @constructor Create empty Localization key builder
 */
class LocalizationKeyBuilder(
    private val source: String,
    private val containerId: Int,
    private val key: String,
    private val actor: String,
    private val originalText: String,
    private val formattedText: String,
    private val context: String,
    private val timing: String,
    private val voice: String,
    private val dub: String,
    private val noteDub: String,
) {
    private val translateTextBuilder = StringBuilder()

    /**
     * Append translate segment
     *
     * @param segment
     */
    fun appendTranslateSegment(segment: LocalizationKeySegment) {
        this.translateTextBuilder.append(segment.prefix).append(segment.activeTranslateText).append(segment.suffix)
    }

    /**
     * Build
     *
     * @return
     */
    fun build(): KeyLocalization {
        return KeyLocalization(
            source = this.source,
            containerId = this.containerId,
            key = this.key,
            originalText = this.originalText.unescapeMeta(),
            translateText = this.formattedText.ifEmpty { translateTextBuilder.toString() }.unescapeMeta(),
            actor = this.actor,
            context = this.context,
            timing = this.timing,
            voice = this.voice,
            dub = this.dub,
            noteDub = this.noteDub,
        )
    }

    companion object {
        val empty = LocalizationKeyBuilder("" ,-1, "", "", "", "", "", "", "", "", "")
    }

    private fun String.unescapeMeta(): String {
        return this.replace("\\r", "\r")
            .replace("\\n", "\n")
            .replace("\\t", "\t")
            .replace("\\S", " ")
    }
}