package ua.wyverno

import org.slf4j.LoggerFactory
import ua.wyverno.detroit.localization.parser.spreadsheet.LocalizationSpreadsheetParser

val logger = LoggerFactory.getLogger("Wyverno")

suspend fun main() {
    val stream = object {}.javaClass.getResourceAsStream("/sheet.xlsx")
    val parser = LocalizationSpreadsheetParser.fromInputStream(stream)
    val localization = parser.parse()
    print("Import")
}

