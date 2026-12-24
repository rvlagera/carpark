package dev.themobileapps.cp3.action

import org.apache.poi.xssf.usermodel.XSSFCell
import org.apache.poi.xssf.usermodel.XSSFCellStyle
import org.apache.poi.xssf.usermodel.XSSFRow
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.*
import java.util.*


class CreateExcel(val templatePath: String, val sheetIndex: Int, val savePath: String, val sheetName: String, val placeholders: Map<String, Any>) {

//    /**
//     * Path of the template Excel file.
//     */
//    private var templatePath = ""
//
//    /**
//     * Sheet index of your template.
//     */
//    private var sheetIndex = 0
//
//    /**
//     * Path for the resulting Excel file.
//     */
//    private var savePath = ""
//
//    /**
//     * Sheet name for the resulting Excel workbook.
//     */
//    private var sheetName = ""
//
//    /**
//     * Contains the placeholders together with their value.
//     *
//     *
//     * * Note that the placeholder from the template should starts with dollar
//     * sign (**$**). But dollar sign when putting placeholder in HashMap is
//     * not necessary.
//     * */
//    //private var placeholders: Map<String, Any>? = null
//    private var placeholders = mapOf<String, Any>()
//
    /**
     * Template file.
     */
    private lateinit var templateFile: File

//    /**
//     * Create an Excel file that will contains the process data.
//     *
//     *
//     * You must have the template Excel file before invoking this method,
//     * because this is an dependent processing of Excel file. This needs a
//     * template file to create a resulting Excel file.
//     * *
//     * Note: If save path is null or empty, it will be moved to your
//     * **Desktop** directory. And for file path, null or empty value will be
//     * handled by the IOException. Also the placeholder from the template should
//     * starts with dollar sign (**$**), but not necessary when putting in the
//     * [HashMap]. Ex. map.put("replaceMe", "Hello");
//     * *
//     *
//     * @param templatePath Path of the template Excel file
//     * @param sheetIndex Sheet index of your template
//     * @param savePath Path for the resulting Excel file
//     * @param sheetName Sheet name for the resulting Excel workbook
//     * @param placeholders A [Map] contains the placeholder and value. The
//     * `key` must be a type of [String] or a type of [List]
//     * with a type argument of `List<String`.
//     * `E.g. Map<String, String> or Map<String, List<List<String>>`.
//     */
//    fun CreateExcel2(templatePath: String, sheetIndex: Int, savePath: String,
//        sheetName: String, placeholders: Map<String, Any>) {
//        this.templatePath = templatePath
//        this.sheetIndex = sheetIndex
//        this.savePath = checkSavePath(savePath)
//        this.sheetName = sheetName
//        this.placeholders = placeholders
//    }


    /**
     * Process the creation of the Excel report.
     *
     *
     * @return True if no error occurred during process, otherwise false
     * @since 1.0
     */
    fun execute(): Boolean {
        var result = false
        val templateDesign = getDesign()
        if (templateDesign == null) {
            println("Template file path is invalid [${templatePath}]")
            return false // Return immediately!
        }
        // To ensure that templateFile would have valid value
        templateFile = File(this.templatePath)
        val bis = BufferedInputStream(templateDesign)
        var bos: BufferedOutputStream? = null
        // Load the template file
        try {
            XSSFWorkbook(bis).use { wb ->
                val sheet = wb.getSheetAt(sheetIndex)
                wb.setSheetName(sheetIndex, sheetName) // Override the one on the template
                var row: XSSFRow
                var cell: XSSFCell? = null
                var rowIndex = 0
                var cellIndex = 0
                // New: Cell index of the detail placeholder
                var tempCellIndex = 0
                var cellStr = ""
                // New: User must place #end to tell the program that it is the
                // last row
                // Get row until it reaches the #end
                while (true) {
                    println("$rowIndex - ${sheet.lastRowNum}")
                    try {
                        row = sheet.getRow(rowIndex)

                    } catch (e: NullPointerException) {
                        break

                    }


                    // We only support fixed column length and expanding row.
                    val cellCount = row.getLastCellNum()
                    cellIndex = 0
                    while (cellIndex < cellCount) {
                        try {
                            cell = row.getCell(cellIndex)
                            cellStr = cell.toString()

                        } catch (e: NullPointerException) {
                            break

                        }

//                        cellStr = if (cell == null) "" else cell.toString()

                        // Immediately break if cellStr is #end
                        if (cellStr == "#end") {
                            break
                        }
                        if (isPlaceholder(cellStr)) {
                            setValue(cell, getValue(cellStr))
                        } else if (isDetailPlaceholder(cellStr)) {
                            // Replace the detail placeholder with anything you want,
                            // for now lets replace it with blank
                            setValue(cell, "")

                            // Remove the entire row of detail placeholder
                            // but first we need to get the Cell Style of the
                            // first cell if there's any
                            //final CellStyle style = row.getCell(0).getCellStyle();
                            // Remove the current row
                            sheet.removeRow(row)


                            // This will give a free row for the detail placeholder,
                            // moving the existing rows based on detail row count
                            val detailCount = getValueArr(cellStr).size
                            sheet.shiftRows(rowIndex, rowIndex + detailCount, detailCount)
                            var formatList: List<String?>? = null
                            var formatArr: Array<String?>? = null
                            if (placeholders.containsKey("records_format")) {
                                formatList =
                                    placeholders["records_format"] as List<String?>?
//                                formatArr = arrayOfNulls(formatList!!.size)
                                formatArr = formatList!!.toTypedArray() // formatList.toArray(formatArr)
                            }
                            tempCellIndex = cellIndex
                            var detailLength = 0
                            for (valuesArr in getValueArr(cellStr)) {
                                row = sheet.createRow(rowIndex++)
                                var col = 0
                                for (value in valuesArr) {
                                    val currCell = cellIndex++
                                    cell = row.createCell(currCell)
                                    setValue(cell, value)
                                    if (formatArr != null) {
                                        val style: XSSFCellStyle = wb.createCellStyle()
                                        style.setDataFormat(0.toShort())
                                        if (formatArr[col] == "number") {
                                            style.setDataFormat(3.toShort())
                                        }
                                        if (formatArr[col] == "money") {
                                            style.setDataFormat(4.toShort())
                                        }
                                        cell.setCellStyle(style)
                                    }
                                    col++
                                }
                                cellIndex = tempCellIndex
                                detailLength = valuesArr.size
                            }
                            cellIndex = tempCellIndex + detailLength
                        }
                        cellIndex++
                    }
                    // End the iteration
                    if (isEndingCell(cellStr)) {
                        // Replace the ending cell placeholder with anything you want,
                        // for now lets replace it with blank
                        setValue(row.getCell(0), "")
                        break
                    }
                    rowIndex++
                }

                // Process the creation of the new Excel file
                bos = BufferedOutputStream(FileOutputStream(savePath))
                wb.write(bos)
                bos!!.flush()
                wb.close()
                result = true // Anything looks good!
            }
        } catch (e: IOException) {
            e.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            if (bis != null) {
                try {
                    bis.close()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
            if (bos != null) {
                try {
                    bos!!.close()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }
        return result
    }

    /**
     * Checks if the cell is a placeholder.
     *
     *
     * A placeholder always starts with a *dollar sign (**$**)*.
     *
     * @param cell A cell in instance of String
     * @return True if the cell is a placeholder
     * @since 1.0
     */
    private fun isPlaceholder(cell: String): Boolean {
        return !cell.isEmpty() && cell[0] == '$'
    }

    /**
     * Check if the cell is a detail placeholder.
     *
     *
     * A detail placeholder always starts with *percent sign (**%**)*.
     *
     * @param cell A cell in instance of String
     * @return True if the cell is a detail placeholder
     * @since 2.0
     */
    private fun isDetailPlaceholder(cell: String): Boolean {
        return !cell.isEmpty() && cell[0] == '%'
    }

    /**
     * Check if the cell is the ending cell (**#end**).
     *
     * @param cell A cell in instance of String
     * @return True if the cell is the ending cell
     * @since 2.0
     */
    private fun isEndingCell(cell: String): Boolean {
        return cell.equals("#end", ignoreCase = true)
    }

    /**
     * Get the value from the [HashMap] by key.
     *
     *
     * The **key** is the placeholder from your template Excel file.
     *
     * @param cell A cell in instance of String
     * @return The specified value for the specified placeholder
     * @since 1.0
     */
    private fun getValue(cell: String): String {
        return if (placeholders.containsKey(cell.substring(1))) {
            placeholders[cell.substring(1)] as String
        } else {
            cell
        }
    }

    /**
     * Set value into cell based on `value's` type.
     *
     * @param cell [Cell]
     * @param value A value
     */
    private fun setValue(cell: XSSFCell?, value: String) {
        if (cell != null) {
            if (value.matches("^\\d+$".toRegex())) {
                cell.setCellValue(value.toInt().toString())
            } else if (value.matches("-?\\d+\\.\\d+".toRegex())) {
                cell.setCellValue(value.toDouble())
            } else {
                cell.setCellValue(value)
            }
        }
    }

    /**
     * Get the value of [List] from the [HashMap] by key.
     *
     *
     * The **key** is the placeholder from your template Excel file.
     *
     * @param cell A cell in instance of String
     * @return The specified value for the specified placeholder
     * @since 2.0
     */
    private fun getValueArr(cell: String): List<List<String>> {
        var result: List<List<String>> = Arrays.asList(Arrays.asList(""))
        if (placeholders.containsKey(cell.substring(1))) {
            result = placeholders[cell.substring(1)] as List<List<String>>
        }
        return result
    }

    /**
     * Get the design and convert into [InputStream].
     *
     * @return [InputStream]
     */
    private fun getDesign(): InputStream? {
        var result: InputStream? = null
        if (templatePath.isNotBlank()) {
            try {
                result = if (isAbsolutePath(templatePath)) {
                    FileInputStream(templatePath)
                } else {
                    CreateExcel::class.java.getResourceAsStream("/$templatePath")
                }
                if (result == null) {
                    // Try for relative file
                    templateFile = File(templatePath)
                    result = FileInputStream(templateFile)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return result
    }

    private fun isAbsolutePath(path: String): Boolean {
        return path.startsWith("/") || (path.length > 2 && path.take(2).matches("[A-Z]:".toRegex()))
    }

    /**
     * Check the nullity or emptiness value of save path.
     *
     *
     * *
     * Note: File name will be `out.xlsx` by default.
     * *
     *
     * @return If null or empty, the directory will be moved to your Desktop,
     * otherwise return the user-specified path.
     * @since 1.0
     */
    private fun checkSavePath(savePath: String): String {
        return savePath.ifBlank {
            val path = System.getenv("userprofile") + "/Desktop/out.xlsx"

            println("savePath has null or empty value! This will be moved to $path")
            path
        }
    }

    /**
     * Get the currently loaded template file.
     *
     * @return Current template file
     */
    fun getTemplateFile(): File {
        return templateFile
    }

}