package com.apuri.moneytracker.data

import android.content.ContentResolver
import android.net.Uri
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.util.zip.ZipInputStream

data class ImportResult(
    val transactionsImported: Int,
    val otherExpensesImported: Int
)

object SpreadsheetImporter {

    fun importFromUri(contentResolver: ContentResolver, uri: Uri): Pair<List<TransactionEntity>, List<OtherExpenseEntity>> {
        val mime = contentResolver.getType(uri) ?: ""
        val path = uri.toString().lowercase()
        val isXlsx = mime.contains("spreadsheetml") || path.endsWith(".xlsx")

        val rows: List<List<String>> = contentResolver.openInputStream(uri)?.use { stream ->
            if (isXlsx) parseXlsx(stream) else parseCsv(stream)
        } ?: emptyList()

        return parseRowsToEntities(rows)
    }

    private fun parseCsv(input: InputStream): List<List<String>> {
        val result = mutableListOf<List<String>>()
        BufferedReader(InputStreamReader(input)).use { reader ->
            reader.forEachLine { line ->
                result.add(line.split(",").map { it.trim().removeSurrounding("\"") })
            }
        }
        return result
    }

    private fun parseXlsx(input: InputStream): List<List<String>> {
        val sharedStrings = mutableListOf<String>()
        var sheetXmlBytes: ByteArray? = null

        ZipInputStream(input).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                when {
                    entry.name == "xl/sharedStrings.xml" -> {
                        val bytes = zip.readBytes()
                        sharedStrings.addAll(parseSharedStrings(bytes.inputStream()))
                    }
                    entry.name == "xl/worksheets/sheet1.xml" -> {
                        sheetXmlBytes = zip.readBytes()
                    }
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }

        val bytes = sheetXmlBytes ?: return emptyList()
        return parseSheetXml(bytes.inputStream(), sharedStrings)
    }

    private fun parseSharedStrings(input: InputStream): List<String> {
        val list = mutableListOf<String>()
        val parser = Xml.newPullParser()
        parser.setInput(input, null)
        var event = parser.eventType
        var inSi = false
        val current = StringBuilder()

        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    if (parser.name == "si") {
                        inSi = true
                        current.clear()
                    } else if (inSi && parser.name == "t") {
                        current.append(parser.nextText())
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name == "si" && inSi) {
                        list.add(current.toString())
                        inSi = false
                    }
                }
            }
            event = parser.next()
        }
        return list
    }

    private fun parseSheetXml(input: InputStream, sharedStrings: List<String>): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val parser = Xml.newPullParser()
        parser.setInput(input, null)
        var event = parser.eventType
        var currentRow = mutableListOf<String>()
        var cellType: String? = null
        var colIndex = 0

        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        "row" -> currentRow = mutableListOf()
                        "c" -> {
                            cellType = parser.getAttributeValue(null, "t")
                            val ref = parser.getAttributeValue(null, "r") ?: ""
                            colIndex = columnRefToIndex(ref)
                        }
                        "v" -> {
                            val raw = parser.nextText()
                            val value = if (cellType == "s") {
                                sharedStrings.getOrNull(raw.toIntOrNull() ?: -1) ?: ""
                            } else {
                                raw
                            }
                            while (currentRow.size <= colIndex) currentRow.add("")
                            currentRow[colIndex] = value.trim()
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name == "row" && currentRow.isNotEmpty()) {
                        rows.add(currentRow)
                    }
                }
            }
            event = parser.next()
        }
        return rows
    }

    private fun columnRefToIndex(ref: String): Int {
        var idx = 0
        for (ch in ref) {
            if (ch.isLetter()) {
                idx = idx * 26 + (ch.uppercaseChar() - 'A' + 1)
            } else break
        }
        return (idx - 1).coerceAtLeast(0)
    }

    private fun parseRowsToEntities(rows: List<List<String>>): Pair<List<TransactionEntity>, List<OtherExpenseEntity>> {
        val transactions = mutableListOf<TransactionEntity>()
        val otherExpenses = mutableListOf<OtherExpenseEntity>()

        var currentDate: LocalDate? = null
        var currentOtherMonth = YearMonth.now().toString()
        var inOtherExpensesSection = false

        for (row in rows) {
            val col1 = row.getOrNull(1)?.trim() ?: ""
            val col2 = row.getOrNull(2)?.trim() ?: ""
            val col3 = row.getOrNull(3)?.trim() ?: ""
            val col5 = row.getOrNull(5)?.trim() ?: ""
            val col6 = row.getOrNull(6)?.trim() ?: ""
            val col7 = row.getOrNull(7)?.trim() ?: ""

            // Detect month summary headers like "December Summary" or "January Summary"
            if (col2.endsWith("Summary", ignoreCase = true)) {
                inOtherExpensesSection = false
            }
            if (col5.equals("What", ignoreCase = true) && col6.equals("How much", ignoreCase = true)) {
                inOtherExpensesSection = true
                continue
            }

            // Parse Other Expenses checklist on the right side (cols 5, 6, 7)
            if (inOtherExpensesSection && col5.isNotBlank() && !col5.equals("Paid Expenses Total", ignoreCase = true)) {
                val amt = col6.toDoubleOrNull() ?: 0.0
                val isPaid = col7.equals("true", ignoreCase = true)
                otherExpenses.add(
                    OtherExpenseEntity(
                        yearMonth = currentOtherMonth,
                        title = col5,
                        amount = amt,
                        isPaid = isPaid
                    )
                )
            }

            // Parse Daily Log (col1 = Date, col2 = What for?, col3 = Expenses, col5 = Earnings)
            val parsedDate = parseFlexibleDate(col1)
            if (parsedDate != null) {
                currentDate = parsedDate
                currentOtherMonth = YearMonth.from(parsedDate).toString()
            }

            val dateToUse = currentDate ?: continue
            val ts = dateToUse.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

            val expenseAmt = col3.toDoubleOrNull()
            if (col2.isNotBlank() && expenseAmt != null && expenseAmt > 0) {
                transactions.add(
                    TransactionEntity(
                        title = col2,
                        amount = expenseAmt,
                        type = TransactionType.EXPENSE,
                        category = guessCategory(col2),
                        timestamp = ts
                    )
                )
            }

            val earningsAmt = col5.toDoubleOrNull()
            if (earningsAmt != null && earningsAmt > 0 && !inOtherExpensesSection) {
                transactions.add(
                    TransactionEntity(
                        title = "Earnings",
                        amount = earningsAmt,
                        type = TransactionType.INCOME,
                        category = "Earnings",
                        timestamp = ts
                    )
                )
            }
        }

        return transactions to otherExpenses
    }

    private fun parseFlexibleDate(raw: String): LocalDate? {
        if (raw.isBlank()) return null
        runCatching { return LocalDate.parse(raw) }
        val serial = raw.toDoubleOrNull()
        if (serial != null && serial > 30000 && serial < 100000) {
            return LocalDate.of(1899, 12, 30).plusDays(serial.toLong())
        }
        return null
    }

    private fun guessCategory(title: String): String {
        val lower = title.lowercase()
        return when {
            lower.contains("fare") -> "Fare"
            lower.contains("breakfast") || lower.contains("lunch") || lower.contains("dinner") || lower.contains("yogurt") -> "Food"
            lower.contains("spaylater") || lower.contains("rent") || lower.contains("bill") -> "Bills"
            lower.contains("budol") || lower.contains("shopping") -> "Shopping"
            else -> "Other"
        }
    }
}
