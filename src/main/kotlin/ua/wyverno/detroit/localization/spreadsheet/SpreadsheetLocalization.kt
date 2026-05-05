package ua.wyverno.detroit.localization.spreadsheet

import ua.wyverno.detroit.localization.DetroitLocalization

class SpreadsheetLocalization(
    localization: Map<String, SpreadsheetKey>
) : DetroitLocalization<SpreadsheetKey>(localization) {

    val localizationBySheet: Map<String, Map<String, SpreadsheetKey>> by lazy {
        this.iterator()
            .asSequence()
            .groupBy { it.sheetName }
            .mapValues { (_, keys) -> keys.associateBy { it.qualifiedKey } }
    }

    val voiceLocalizationBySheet: Map<String, Map<String, SpreadsheetKey>> by lazy {
        this.iterator()
            .asSequence()
            .filter { it.isVoice }
            .groupBy { it.sheetName }
            .mapValues { (_, keys) -> keys.associateBy { it.qualifiedKey } }
    }
}