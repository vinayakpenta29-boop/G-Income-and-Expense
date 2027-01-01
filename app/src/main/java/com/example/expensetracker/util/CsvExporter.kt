package com.example.expensetracker.util

import android.content.Context
import android.content.Intent
import com.example.expensetracker.data.TransactionEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {
    fun shareCsv(context: Context, items: List<TransactionEntity>) {
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val sb = StringBuilder("Date,Type,Title,Category,PaymentMethod,Amount,Note\n")
        for (t in items) {
            val date = fmt.format(Date(t.timestampMillis))
            val noteEscaped = t.note.replace("\"", "\"\"")
            val titleEscaped = t.title.replace("\"", "\"\"")
            sb.append("\"$date\",${t.type},\"$titleEscaped\",\"${t.category}\",\"${t.paymentMethod}\",${t.amount},\"$noteEscaped\"\n")
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "ExpenseFlow Export")
            putExtra(Intent.EXTRA_TEXT, sb.toString())
        }
        context.startActivity(Intent.createChooser(intent, "Export Transactions CSV"))
    }
}
