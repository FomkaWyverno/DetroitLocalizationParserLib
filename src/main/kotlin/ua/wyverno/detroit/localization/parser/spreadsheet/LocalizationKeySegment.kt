package ua.wyverno.detroit.localization.parser.spreadsheet

import org.apache.poi.ss.usermodel.Row
import ua.wyverno.detroit.localization.parser.spreadsheet.extensions.getValue
import ua.wyverno.detroit.localization.parser.spreadsheet.extensions.getValueOrEmpty

/**
 * Localization key segment
 *
 * @property containerId
 * @property key
 * @property prefix
 * @property suffix
 * @property gameText
 * @property actor
 * @property translateText
 * @property editText
 * @property context
 * @property timing
 * @property formattedText
 * @property voice
 * @property dub
 * @property noteDub
 * @constructor Create Localization key segment
 */
class LocalizationKeySegment(
    val containerId: String,
    val key: String,
    val prefix: String,
    val suffix: String,
    val gameText: String,
    val actor: String,
    val translateText: String,
    val editText: String,
    val context: String,
    val timing: String,
    val formattedText: String,
    val voice: String,
    val dub: String,
    val noteDub: String,
) {
    val activeTranslateText: String
        get() = editText.ifEmpty { translateText }



    override fun toString(): String {
        return "ID: $containerId " +
                "| Key: $key " +
                "| Prefix: $prefix " +
                "| Suffix: $suffix " +
                "| Game-Text: ${gameText.take(25)} " +
                "| Actor: $actor " +
                "| TranslateText: ${translateText.take(25)} " +
                "| Context : ${context.take(10)} " +
                "| Timing : $timing " +
                "| Formatted Text: ${formattedText.take(10)} " +
                "| Voice: ${voice.take(10)} " +
                "| Dub: ${dub.take(10)} " +
                "| Note-Dub: ${noteDub.take(30)}"
    }
    companion object {
        fun fromRow(row: Row, header: SheetHeader): LocalizationKeySegment {
            return LocalizationKeySegment(
                containerId = row.getValue(header, "Container-ID"),
                key = row.getValue(header, "Key-Translate"),
                prefix = row.getValue(header, "Prefix"),
                suffix = row.getValue(header, "Suffix"),
                gameText = row.getValue(header, "Game-Text"),
                actor = row.getValueOrEmpty(header, "Актор"),
                translateText = row.getValue(header, "Translate-Text"),
                editText = row.getValue(header, "Edit-Text"),
                context = row.getValue(header, "Context"),
                timing = row.getValue(header, "Timing"),
                formattedText = row.getValueOrEmpty(header, "Formatted-Text"),
                voice = row.getValueOrEmpty(header, "Voice"),
                dub = row.getValueOrEmpty(header, "Dub"),
                noteDub = row.getValueOrEmpty(header, "Note-Dub")
            )
        }
    }
}