package ua.wyverno.detroit.localization.spreadsheet

import ua.wyverno.detroit.localization.KeyLocalization

class SpreadsheetKey(
    containerId: Int,
    key: String,
    text: String,

    val sheetName: String,
    val translateText: String,
    val actor: String,
    val context: String,
    val timing: String,
    val voice: String,
    val dub: String,
    val noteDub: String
) : KeyLocalization(containerId, key, text) {
    companion object {
        private val TAGS_REGEX = Regex("\\{.*?}|<.*?>")
        private val VOICE_TAGS = Regex("\\{.*?}")
    }

    val isTranslated: Boolean
        get() = this.translateText.replace(TAGS_REGEX, "").trim().isNotEmpty()

    val isVoice: Boolean
        get() = voice.isNotEmpty()

    val isNotVoice: Boolean
        get() = !isVoice

    val isDub: Boolean get() = dub.startsWith("https://")
    val isNotDub: Boolean get() = !this.isDub

    val phrases: List<String>
        get() {
            if (this.isNotVoice) return emptyList()

            return this.translateText
                .split(VOICE_TAGS)
                .map { word -> word.trim() }
                .filter { word -> word.isNotEmpty() }

        }
}