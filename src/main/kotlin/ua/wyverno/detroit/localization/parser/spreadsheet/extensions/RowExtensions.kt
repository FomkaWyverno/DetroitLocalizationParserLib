package ua.wyverno.detroit.localization.parser.spreadsheet.extensions

import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.ss.usermodel.DataFormatter
import org.apache.poi.ss.usermodel.Row
import ua.wyverno.detroit.localization.parser.spreadsheet.SheetHeader
import ua.wyverno.detroit.localization.parser.spreadsheet.exceptions.SheetMissHeaderException

private val defaultFormatter = DataFormatter()

fun Row.isEmpty(): Boolean {
    return this.all { cell ->
                cell.cellType == CellType.BLANK ||
                (cell.cellType == CellType.STRING && cell.stringCellValue.isEmpty())
    }
}

fun Row.isNotEmpty(): Boolean = !isEmpty()

fun Row.getValue(header: SheetHeader, headerName: String, formatter: DataFormatter = defaultFormatter): String {
    val index = header.getHeaderIndexByName(headerName)
    val cell = this.getCell(index)
    return formatter.formatCellValue(cell).trim()
}

fun Row.getValueOrEmpty(header: SheetHeader, headerName: String, formatter: DataFormatter = defaultFormatter): String {
    try {
        val index = header.getHeaderIndexByName(headerName)
        val cell = this.getCell(index)
        return formatter.formatCellValue(cell).trim()
    } catch (_: SheetMissHeaderException) {
        return ""
    }
}