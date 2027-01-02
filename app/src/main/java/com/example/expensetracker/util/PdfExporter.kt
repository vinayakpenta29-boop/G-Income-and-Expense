package com.example.expensetracker.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.expensetracker.data.TransactionEntity
import com.example.expensetracker.data.TransactionType
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class StatementSummary(
    val balance: Double,
    val income: Double,
    val expense: Double,
    val cashBalance: Double,
    val bankBalance: Double,
    val monthlyBudget: Double
)

object PdfExporter {
    private const val PAGE_WIDTH = 595   // A4 pt
    private const val PAGE_HEIGHT = 842  // A4 pt
    private const val MARGIN = 32f

    fun sharePdf(
        context: Context,
        items: List<TransactionEntity>,
        summary: StatementSummary
    ) {
        val localeIn = Locale("en", "IN")
        val currency = NumberFormat.getCurrencyInstance(localeIn)
        val dateFmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        val stampFmt = SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.getDefault())

        val doc = PdfDocument()
        var pageNumber = 1

        val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, PAGE_WIDTH.toFloat(), 126f,
                intArrayOf(
                    Color.parseColor("#980F30"),
                    Color.parseColor("#BE123C"),
                    Color.parseColor("#881337")
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subBannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(225, 255, 255, 255)
            textSize = 10.5f
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 12f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val kpiCardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F8FAFC")
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#980F30")
        }
        val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val rowAltPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F8FAFC")
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 9f
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 8f
        }
        val incomePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#16A34A")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val expensePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DC2626")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val transferPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0369A1")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val kpiValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 11.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        fun startPage(isFirst: Boolean): Pair<PdfDocument.Page, Float> {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            val page = doc.startPage(pageInfo)
            val canvas = page.canvas

            var y = if (isFirst) {
                drawFirstPageHeader(
                    canvas = canvas,
                    summary = summary,
                    currency = currency,
                    generatedAt = dateFmt.format(Date()),
                    itemCount = items.size,
                    bannerPaint = bannerPaint,
                    titlePaint = titlePaint,
                    subBannerPaint = subBannerPaint,
                    sectionPaint = sectionPaint,
                    kpiCardPaint = kpiCardPaint,
                    borderPaint = borderPaint,
                    mutedPaint = mutedPaint,
                    kpiValuePaint = kpiValuePaint
                )
            } else {
                canvas.drawText(
                    "ExpenseFlow Statement (Continued)",
                    MARGIN,
                    MARGIN + 12f,
                    sectionPaint
                )
                MARGIN + 26f
            }

            y = drawTableHeader(canvas, y, headerBgPaint, headerTextPaint)
            return page to y
        }

        var (currentPage, y) = startPage(isFirst = true)
        val usableWidth = PAGE_WIDTH - MARGIN * 2

        items.forEachIndexed { index, item ->
            val noteLines = if (item.note.isNotBlank()) {
                wrapText(item.note, mutedPaint, usableWidth - 110f).take(3)
            } else {
                emptyList()
            }
            val rowHeight = 32f + (noteLines.size * 10.5f)

            if (y + rowHeight > PAGE_HEIGHT - 44f) {
                drawFooter(currentPage.canvas, pageNumber, mutedPaint)
                doc.finishPage(currentPage)
                pageNumber++
                val next = startPage(isFirst = false)
                currentPage = next.first
                y = next.second
            }

            val canvas = currentPage.canvas
            if (index % 2 == 1) {
                canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowHeight, rowAltPaint)
            }
            canvas.drawLine(MARGIN, y + rowHeight, PAGE_WIDTH - MARGIN, y + rowHeight, borderPaint)

            val dateStr = SimpleDateFormat("dd MMM yy", Locale.getDefault()).format(Date(item.timestampMillis))
            val routeOrCat = if (item.type == TransactionType.TRANSFER) {
                "${item.paymentMethod} → ${item.toAccount}"
            } else {
                "${item.category} • ${item.paymentMethod}"
            }

            val titleShort = ellipsize(item.title, textPaint, 235f)
            val subShort = ellipsize("$dateStr • $routeOrCat", mutedPaint, 235f)

            canvas.drawText(titleShort, MARGIN + 8f, y + 14f, textPaint)
            canvas.drawText(subShort, MARGIN + 8f, y + 25f, mutedPaint)

            var noteY = y + 36f
            noteLines.forEach { line ->
                canvas.drawText("Note: $line", MARGIN + 14f, noteY, mutedPaint)
                noteY += 10.5f
            }

            val (prefix, amountPaint) = when (item.type) {
                TransactionType.INCOME -> "+" to incomePaint
                TransactionType.EXPENSE -> "-" to expensePaint
                TransactionType.TRANSFER -> "⇄ " to transferPaint
            }
            val amountStr = prefix + currency.format(item.amount)
            val amountWidth = amountPaint.measureText(amountStr)
            canvas.drawText(
                amountStr,
                PAGE_WIDTH - MARGIN - 8f - amountWidth,
                y + 18f,
                amountPaint
            )

            y += rowHeight
        }

        drawFooter(currentPage.canvas, pageNumber, mutedPaint)
        doc.finishPage(currentPage)

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "ExpenseFlow_Statement_${stampFmt.format(Date())}.pdf")
        FileOutputStream(file).use { out -> doc.writeTo(out) }
        doc.close()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "ExpenseFlow Financial Statement")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Statement PDF"))
    }

    private fun drawFirstPageHeader(
        canvas: Canvas,
        summary: StatementSummary,
        currency: NumberFormat,
        generatedAt: String,
        itemCount: Int,
        bannerPaint: Paint,
        titlePaint: Paint,
        subBannerPaint: Paint,
        sectionPaint: Paint,
        kpiCardPaint: Paint,
        borderPaint: Paint,
        mutedPaint: Paint,
        kpiValuePaint: Paint
    ): Float {
        val bannerRect = RectF(MARGIN, MARGIN, PAGE_WIDTH - MARGIN, MARGIN + 92f)
        canvas.drawRoundRect(bannerRect, 14f, 14f, bannerPaint)
        canvas.drawText("ExpenseFlow", MARGIN + 18f, MARGIN + 34f, titlePaint)
        canvas.drawText(
            "Personal Ledger Statement  •  Generated $generatedAt  •  $itemCount entries",
            MARGIN + 18f,
            MARGIN + 56f,
            subBannerPaint
        )
        canvas.drawText(
            "Monthly Budget: ${currency.format(summary.monthlyBudget)}",
            MARGIN + 18f,
            MARGIN + 76f,
            subBannerPaint
        )

        val topKpi = MARGIN + 106f
        val gap = 10f
        val cardW = (PAGE_WIDTH - MARGIN * 2 - gap * 2) / 3f
        val cardH = 54f

        val cards = listOf(
            "NET BALANCE" to currency.format(summary.balance),
            "TOTAL INCOME" to currency.format(summary.income),
            "TOTAL EXPENSE" to currency.format(summary.expense)
        )
        cards.forEachIndexed { idx, (label, value) ->
            val left = MARGIN + idx * (cardW + gap)
            val rect = RectF(left, topKpi, left + cardW, topKpi + cardH)
            canvas.drawRoundRect(rect, 10f, 10f, kpiCardPaint)
            canvas.drawRoundRect(rect, 10f, 10f, borderPaint)
            canvas.drawText(label, left + 10f, topKpi + 19f, mutedPaint)
            canvas.drawText(ellipsize(value, kpiValuePaint, cardW - 20f), left + 10f, topKpi + 40f, kpiValuePaint)
        }

        val acctLineY = topKpi + cardH + 18f
        canvas.drawText(
            "Cash: ${currency.format(summary.cashBalance)}    |    Bank / UPI: ${currency.format(summary.bankBalance)}",
            MARGIN,
            acctLineY,
            mutedPaint
        )

        canvas.drawText("Transactions", MARGIN, acctLineY + 20f, sectionPaint)
        return acctLineY + 28f
    }

    private fun drawTableHeader(
        canvas: Canvas,
        y: Float,
        headerBgPaint: Paint,
        headerTextPaint: Paint
    ): Float {
        val rect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 24f)
        canvas.drawRoundRect(rect, 6f, 6f, headerBgPaint)
        canvas.drawText("TRANSACTION / ACCOUNT / NOTE", MARGIN + 8f, y + 15.5f, headerTextPaint)
        val rightLabel = "AMOUNT"
        val w = headerTextPaint.measureText(rightLabel)
        canvas.drawText(rightLabel, PAGE_WIDTH - MARGIN - 8f - w, y + 15.5f, headerTextPaint)
        return y + 28f
    }

    private fun drawFooter(canvas: Canvas, pageNumber: Int, mutedPaint: Paint) {
        val y = PAGE_HEIGHT - 20f
        canvas.drawText("ExpenseFlow • Confidential Personal Report", MARGIN, y, mutedPaint)
        val pageText = "Page $pageNumber"
        val w = mutedPaint.measureText(pageText)
        canvas.drawText(pageText, PAGE_WIDTH - MARGIN - w, y, mutedPaint)
    }

    private fun ellipsize(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end--
        }
        return text.substring(0, end) + "…"
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.isEmpty()) return emptyList()
        val lines = mutableListOf<String>()
        var current = words.first()
        for (w in words.drop(1)) {
            val candidate = "$current $w"
            if (paint.measureText(candidate) <= maxWidth) {
                current = candidate
            } else {
                lines.add(current)
                current = w
            }
        }
        lines.add(current)
        return lines
    }
}
