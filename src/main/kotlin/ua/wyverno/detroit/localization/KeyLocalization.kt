package ua.wyverno.detroit.localization

class KeyLocalization(
    val source: String,
    val containerId: Int,
    val key: String,
    val originalText: String,
    val translateText: String,
    val actor: String,
    val context: String,
    val timing: String,
    val voice: String,
    val dub: String,
    val noteDub: String
) {
    companion object {
        private val TAGS_REGEX = Regex("\\{.*?}|<.*?>")
    }
    val isTranslated: Boolean
        get () = this.translateText.replace(TAGS_REGEX, "").trim().isNotEmpty()

    val isVoice: Boolean
        get () = voice.isNotEmpty()


}