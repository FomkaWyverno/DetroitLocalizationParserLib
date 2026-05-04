package ua.wyverno.detroit.localization.spreadsheet

import ua.wyverno.detroit.localization.DetroitLocalization

class SpreadsheetLocalization(
    localizationMap: Map<Int, Map<String, SpreadsheetKey>>,
) : DetroitLocalization<SpreadsheetKey>(localizationMap) {

    val localizationMapBySheet: Map<String, Map<Int, Map<String, SpreadsheetKey>>> by lazy {
        this.iterator().asSequence()
            .groupBy { it.sheetName }
            .mapValues { (_, itemsInSheet) ->
                itemsInSheet.groupBy { it.containerId }
                    .mapValues { (_, itemsInContainers) ->
                        itemsInContainers.associateBy { it.key }
                    }
            }
    }
}