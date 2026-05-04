package ua.wyverno.detroit.localization.spreadsheet

import ua.wyverno.detroit.localization.KeyLocalization

class SpreadsheetKeyLocalization(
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
): KeyLocalization(containerId, key, text) {
    companion object {
        private val TAGS_REGEX = Regex("\\{.*?}|<.*?>")
    }
    val isTranslated: Boolean
        get () = this.translateText.replace(TAGS_REGEX, "").trim().isNotEmpty()

    val isVoice: Boolean
        get () = voice.isNotEmpty()
}