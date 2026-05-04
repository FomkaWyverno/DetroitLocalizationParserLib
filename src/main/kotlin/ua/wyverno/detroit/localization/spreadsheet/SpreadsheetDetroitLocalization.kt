package ua.wyverno.detroit.localization.spreadsheet

import ua.wyverno.detroit.localization.DetroitLocalization

class SpreadsheetDetroitLocalization(
    localizationMap: Map<Int, Map<String, SpreadsheetKeyLocalization>>,
) : DetroitLocalization<SpreadsheetKeyLocalization>(localizationMap) {

    val localizationMapBySheet: Map<String, Map<Int, Map<String, SpreadsheetKeyLocalization>>> by lazy {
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