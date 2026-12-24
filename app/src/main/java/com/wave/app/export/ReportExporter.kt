package com.wave.app.export

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.wave.app.data.Expense
import com.wave.app.data.Income
import com.wave.app.util.categoryType
import com.wave.app.util.date
import com.wave.app.util.displayName
import com.wave.app.util.formatMoney
import com.wave.app.util.formatSignedMoney
import com.wave.app.util.inMonth
import com.wave.app.util.incomeTotal
import com.wave.app.util.incomesInMonth
import com.wave.app.util.total
import com.wave.app.util.totalsByCategory
import com.wave.app.util.turkishLocale
import java.io.File
import java.time.YearMonth

class ReportExporter(private val context: Context) {
    fun exportPdf(month: YearMonth, allExpenses: List<Expense>, allIncomes: List<Income>): File {
        val expenses = allExpenses.inMonth(month).sortedBy { it.dateEpochDay }
        val incomes = allIncomes.incomesInMonth(month)
        val document = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 40f
        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas
        var y = margin

        val titlePaint = Paint().apply {
            color = Color.rgb(27, 139, 180)
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
        }
        val headerPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
        }
        val textPaint = Paint().apply {
            color = Color.BLACK
            textSize = 12f
        }
        val amountPaint = Paint(textPaint).apply { textAlign = Paint.Align.RIGHT }

        fun newLine(height: Float) {
            y += height
            if (y > pageHeight - margin) {
                document.finishPage(page)
                pageNumber++
                page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                y = margin + height
            }
        }

        fun row(label: String, value: String, paint: Paint = textPaint) {
            newLine(20f)
            canvas.drawText(label, margin, y, paint)
            canvas.drawText(value, pageWidth - margin, y, amountPaint)
        }

        newLine(10f)
        canvas.drawText("Wave - ${month.displayName()} Özeti", margin, y, titlePaint)
        newLine(16f)

        val incomeTotal = incomes.incomeTotal()
        val expenseTotal = expenses.total()
        row("Toplam gelir", formatMoney(incomeTotal))
        row("Toplam harcama", formatMoney(expenseTotal))
        row("Ay sonu birikim", formatSignedMoney(incomeTotal - expenseTotal), headerPaint)

        newLine(30f)
        canvas.drawText("Kategorilere göre harcamalar", margin, y, headerPaint)
        expenses.totalsByCategory().forEach { row(it.category.label, formatMoney(it.total)) }

        newLine(30f)
        canvas.drawText("Tüm harcamalar", margin, y, headerPaint)
        expenses.forEach { expense ->
            val description = listOf(expense.categoryType.label, expense.note).filter { it.isNotBlank() }.joinToString(" - ")
            row("${expense.date.dayOfMonth.toString().padStart(2, '0')}.${month.monthValue.toString().padStart(2, '0')}  $description", formatMoney(expense.amount))
        }

        document.finishPage(page)
        val file = exportFile("wave-${month}.pdf")
        file.outputStream().use { document.writeTo(it) }
        document.close()
        return file
    }

    fun exportCsv(month: YearMonth, allExpenses: List<Expense>, allIncomes: List<Income>): File {
        val builder = StringBuilder()
        builder.append('\uFEFF')
        builder.append("Tarih;Tür;Kategori;Açıklama;Tutar\n")
        allIncomes.incomesInMonth(month).sortedBy { it.dateEpochDay }.forEach {
            builder.append("${it.date};Gelir;-;${clean(it.title)};${csvAmount(it.amount)}\n")
        }
        allExpenses.inMonth(month).sortedBy { it.dateEpochDay }.forEach {
            builder.append("${it.date};Harcama;${it.categoryType.label};${clean(it.note)};${csvAmount(-it.amount)}\n")
        }
        val file = exportFile("wave-${month}.csv")
        file.writeText(builder.toString(), Charsets.UTF_8)
        return file
    }

    fun share(file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val mimeType = if (file.extension == "pdf") "application/pdf" else "text/csv"
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(sendIntent, "Raporu paylaş").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun exportFile(name: String): File {
        val folder = File(context.cacheDir, "exports").apply { mkdirs() }
        return File(folder, name)
    }

    private fun clean(text: String) = text.replace(";", ",").replace("\n", " ")

    private fun csvAmount(amount: Double) = String.format(turkishLocale, "%.2f", amount)
}
