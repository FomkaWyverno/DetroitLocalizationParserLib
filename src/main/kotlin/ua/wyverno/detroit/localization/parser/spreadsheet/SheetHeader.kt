package ua.wyverno.detroit.localization.parser.spreadsheet

import org.apache.poi.ss.usermodel.Row
import ua.wyverno.detroit.localization.parser.spreadsheet.exceptions.SheetMissHeaderException

/**
 * Sheet header
 *
 * @property header
 * @constructor Create Sheet header
 */
class SheetHeader(private val header: Row) {

    private val headerMap = mutableMapOf<String, Int>()

    init {
        this.header.asSequence()
            .forEach { cell ->
                val headerName = cell.stringCellValue
                if (headerName.isNotEmpty()) {
                    headerMap[headerName] = cell.columnIndex
                }
            }
    }

    val sheetName: String get() = this.header.sheet.sheetName

    /**
     * Get header index by name
     *
     * @param headerName
     * @return
     */
    fun getHeaderIndexByName(headerName: String): Int {
        if (this.headerMap.containsKey(headerName)) return this.headerMap.getValue(headerName)
        throw SheetMissHeaderException("Sheet - ${this.sheetName} not found header - $headerName")
    }
}