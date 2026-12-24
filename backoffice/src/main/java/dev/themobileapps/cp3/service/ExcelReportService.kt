package dev.themobileapps.cp3.service

import org.apache.poi.ss.usermodel.*
import org.apache.poi.ss.util.CellRangeAddress
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.FileOutputStream
import java.math.BigDecimal

class ExcelReportService(private val filePath: String) {
    private val workbook: Workbook = XSSFWorkbook()
    private val sheets: MutableList<ExcelReportSheet> = mutableListOf()
    private val cellStyles = mutableMapOf<String, CellStyle>()

    fun createSheet(name: String, columnWidths: List<Int>): Int {
        val sheet = workbook.createSheet(name)
        for (i in columnWidths.indices) {
            sheet.setColumnWidth(i, columnWidths[i] * 256)
        }
        val excelSheet = ExcelReportSheet(name, sheet)
        sheets.add(excelSheet)
        return sheets.size - 1
    }

    fun writeBlankRow(sheetIndex: Int, rowHeight: Float = 16f) {
        val sheet = sheets[sheetIndex].sheet
        val row = sheet.createRow(sheets[sheetIndex].rowIndex++)
        row.heightInPoints = rowHeight
    }

    fun writeSection(sheetIndex: Int, data: List<List<Any?>>, styles: List<List<Any?>>, rowHeight: Float = 16f) {
        val sheet = sheets[sheetIndex].sheet
        data.forEachIndexed { rowIndex, row ->
            val excelRow = sheet.createRow(sheets[sheetIndex].rowIndex++)
            excelRow.heightInPoints = rowHeight
            row.forEachIndexed { columnIndex, value ->
                val cell = excelRow.createCell(columnIndex)
                if (value != null) {
                    if (styles.isNotEmpty() && styles[rowIndex].isNotEmpty()) {
                        if (styles[rowIndex][columnIndex] != null && styles[rowIndex][columnIndex] is String) {
                            applyCellStyle(cell, styles[rowIndex][columnIndex] as String)
                        }
                    }
                    when (value) {
                        is String -> cell.setCellValue(value)
                        is Int -> cell.setCellValue(value.toDouble())
                        is BigDecimal -> cell.setCellValue(value.toDouble())
                        is Double -> cell.setCellValue(value)
                        is Boolean -> cell.setCellValue(value)
                        else -> cell.setCellValue(value.toString())
                    }
                }
            }
        }
    }

    fun createTable(sheetIndex: Int, headers: List<String>, styles: List<Any?>, rowHeight: Float = 16f) {
        val sheet = sheets[sheetIndex].sheet
        val row = sheet.createRow(sheets[sheetIndex].rowIndex++)
        row.heightInPoints = rowHeight
        val withTotals = mutableListOf<Boolean>()
        headers.forEachIndexed { index, text ->
            var displayText = text
            var isMerged = false
            if (displayText.lowercase().contains("{m}")) {
                displayText = displayText.replace("{m}", "")
                isMerged = true
            }
            if (displayText.lowercase().endsWith("{t}")) {
                displayText = displayText.substring(0, displayText.length - 3)
                withTotals.add(true)
            } else {
                withTotals.add(false)
            }
            val cell = row.createCell(index)
            cell.setCellValue(displayText)
            applyCellStyle(cell, "b,c")
            if (isMerged) {
                val cellRange = CellRangeAddress(row.rowNum, row.rowNum, index, index + 1)
                sheet.addMergedRegion(cellRange)
            }
        }
        sheets[sheetIndex].activeTable = ActiveTable(styles, withTotals)
    }

    fun createTableMultiHeader(sheetIndex: Int, headers: List<List<String>>, styles: List<Any?>, rowHeight: Float = 16f) {
        val sheet = sheets[sheetIndex].sheet
        val withTotals = mutableListOf<Boolean>()
        headers.forEach { headerRow ->
            val row = sheet.createRow(sheets[sheetIndex].rowIndex++)
            row.heightInPoints = rowHeight
            var firstHeaderRow = true
            headerRow.forEachIndexed { index, text ->
                var displayText = text
                var isMerged = false
                if (displayText.lowercase().contains("{m}")) {
                    displayText = displayText.replace("{m}", "")
                    isMerged = true
                }
                if (displayText.lowercase().endsWith("{t}")) {
                    displayText = displayText.substring(0, displayText.length - 3)
                    if (firstHeaderRow) {
                        withTotals.add(true)
                    }
                } else {
                    if (firstHeaderRow) {
                        withTotals.add(false)
                    }
                }
                val cell = row.createCell(index)
                cell.setCellValue(displayText)
                applyCellStyle(cell, "b,c")
                if (isMerged) {
                    val cellRange = CellRangeAddress(row.rowNum, row.rowNum, index, index + 1)
                    sheet.addMergedRegion(cellRange)
                }
                firstHeaderRow = false
            }
        }
        sheets[sheetIndex].activeTable = ActiveTable(styles, withTotals)
    }

    fun writeTableRow(sheetIndex: Int, data: List<Any?>, rowHeight: Float = 16f) {
        val sheet = sheets[sheetIndex].sheet
        val activeTable = sheets[sheetIndex].activeTable
        if (activeTable != null) {
            val row = sheet.createRow(sheets[sheetIndex].rowIndex++)
            if (sheets[sheetIndex].activeTable?.startRow == 0) {
                sheets[sheetIndex].activeTable?.startRow = row.rowNum
            }
            row.heightInPoints = rowHeight
            val styles = activeTable.columnStyles
            data.forEachIndexed { index, value ->
                val cell = row.createCell(index)
                if (value != null) {
                    if (styles.isNotEmpty() && styles[index] != null && styles[index] is String) {
                        applyCellStyle(cell, styles[index] as String)
                    }
                    when (value) {
                        is String -> cell.setCellValue(value)
                        is Int -> cell.setCellValue(value.toDouble())
                        is BigDecimal -> cell.setCellValue(value.toDouble())
                        is Double -> cell.setCellValue(value)
                        is Boolean -> cell.setCellValue(value)
                        else -> cell.setCellValue(value.toString())
                    }
                }
            }
        }
    }

    fun writeTableTotals(sheetIndex: Int, rowHeight: Float = 16f) {
        val sheet = sheets[sheetIndex].sheet
        val activeTable = sheets[sheetIndex].activeTable
        if (activeTable != null && activeTable.startRow > 0) {
            val row = sheet.createRow(sheets[sheetIndex].rowIndex++)
            row.heightInPoints = rowHeight
            val withTotals = activeTable.withTotals
            val startRow = activeTable.startRow
            val styles = activeTable.columnStyles
            val lastRow = sheets[sheetIndex].rowIndex - 1
            val firstRow = startRow + 1
            val lastColumn = withTotals.size - 1
            for (i in 0..lastColumn) {
                val cell = row.createCell(i)
                if (styles.isNotEmpty() && styles[i] != null && styles[i] is String) {
                    applyCellStyle(cell, styles[i] as String)
                }
                if (withTotals[i]) {
                    val cellRange = CellRangeAddress(firstRow - 1, lastRow - 1, i, i)
                    //cellRange.formatAsString(sheet.sheetName, true)
                    val cellFormula = "SUM(${cellRange.formatAsString()})"
                    cell.cellFormula = cellFormula
                }
            }
            sheets[sheetIndex].activeTable = null
        }
    }

    fun save() {
        FileOutputStream(filePath).use { outputStream ->
            workbook.write(outputStream)
        }
    }

    private fun applyCellStyle(cell: Cell, styles: String) {
        if (cellStyles.containsKey(styles)) {
            cell.cellStyle = cellStyles[styles]
            return
        }

        val cellStyle = workbook.createCellStyle()

        styles.split(",").forEach { styleCode ->
            when (styleCode.trim()) {
                "l" -> cellStyle.alignment = HorizontalAlignment.LEFT
                "r" -> cellStyle.alignment = HorizontalAlignment.RIGHT
                "c" -> cellStyle.alignment = HorizontalAlignment.CENTER
                "n" -> {
                    cellStyle.dataFormat = 41 // Number format
                }
                "a" -> {
                    cellStyle.dataFormat = 43 // Amount format
                }
                "b" -> {
                    val font = workbook.createFont()
                    font.bold = true
                    cellStyle.setFont(font)
                }
                "i" -> {
                    val font = workbook.createFont()
                    font.italic = true
                    cellStyle.setFont(font)
                }
                "u" -> {
                    val font = workbook.createFont()
                    font.underline = FontUnderline.SINGLE.byteValue
                    cellStyle.setFont(font)
                }
//                "m" -> {
//                    cell.sheet.addMergedRegion(CellRangeAddress(cell.rowIndex, cell.rowIndex, cell.columnIndex, cell.columnIndex + 1))
//                }
            }
        }

        cell.cellStyle = cellStyle
        cellStyles[styles] = cellStyle
    }

}

data class ExcelReportSheet(
    val name: String,
    val sheet: Sheet,
    var rowIndex: Int = 0,
    var activeTable: ActiveTable? = null
)

data class ActiveTable(
    val columnStyles: List<Any?>,
    val withTotals: List<Boolean>,
    var startRow: Int = 0
)

data class Section(
    val rows: List<List<Any?>>,
    val styles: List<List<Any?>>
)

data class TableHeader(
    val columns: List<String>,
    val styles: List<Any?>
)

data class TableHeaderMultiple(
    val columnList: List<List<String>>,
    val styles: List<Any?>
)