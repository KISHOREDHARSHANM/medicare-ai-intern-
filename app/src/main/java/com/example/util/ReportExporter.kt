package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.data.local.AssessmentEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {

    const val MEDICAL_DISCLAIMER =
        "MEDICARE AI provides educational health-risk assessments and is not a substitute for professional medical advice, diagnosis or treatment. Consult a qualified healthcare professional for medical decisions."

    fun formatTimestamp(epochMs: Long): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
        return sdf.format(Date(epochMs))
    }

    fun printAssessmentReport(context: Context, assessment: AssessmentEntity, patientName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "MedicareAI_${assessment.type}_Report"

        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: android.os.Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                val document = PdfDocument()
                try {
                    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                    val page = document.startPage(pageInfo)
                    drawPdfPage(page.canvas, assessment, patientName)
                    document.finishPage(page)

                    FileOutputStream(destination.fileDescriptor).use { out ->
                        document.writeTo(out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                } finally {
                    document.close()
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }

    fun shareAssessmentPdf(context: Context, assessment: AssessmentEntity, patientName: String): Result<Unit> {
        return try {
            val dir = File(context.cacheDir, "reports").apply { mkdirs() }
            val pdfFile = File(dir, "medicare_ai_report_${assessment.id.take(8)}.pdf")
            val document = PdfDocument()
            try {
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                val page = document.startPage(pageInfo)
                drawPdfPage(page.canvas, assessment, patientName)
                document.finishPage(page)
                FileOutputStream(pdfFile).use { document.writeTo(it) }
            } finally {
                document.close()
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "MEDICARE AI Health Risk Report")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share or Save PDF Report"))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun shareJsonExport(context: Context, jsonContent: String): Result<Unit> {
        return try {
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, "medicare_ai_data_export.json")
            file.writeText(jsonContent)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "MEDICARE AI Personal Health Export")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Export Personal Data (JSON)"))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun drawPdfPage(
        canvas: android.graphics.Canvas,
        assessment: AssessmentEntity,
        patientName: String
    ) {
        val headerPaint = Paint().apply {
            color = Color.parseColor("#153B50")
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, 595f, 90f, headerPaint)

        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            color = Color.parseColor("#E8F5F3")
            textSize = 11f
            isAntiAlias = true
        }
        canvas.drawText("MEDICARE AI — Health Risk Assessment Report", 36f, 42f, titlePaint)
        canvas.drawText("Smarter Health Insights. Better Awareness.", 36f, 64f, subtitlePaint)

        val labelPaint = Paint().apply {
            color = Color.parseColor("#71808A")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#192B35")
            textSize = 12f
            isAntiAlias = true
        }

        var y = 122f
        val diseaseTitle = if (assessment.type == "DIABETES") "Diabetes Risk Assessment" else "Heart Disease Risk Assessment"
        canvas.drawText("Assessment: $diseaseTitle", 36f, y, bodyPaint.apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 15f
        })
        bodyPaint.typeface = Typeface.DEFAULT
        bodyPaint.textSize = 12f
        y += 22f
        canvas.drawText("User: ${patientName.ifBlank { "Registered User" }}", 36f, y, bodyPaint)
        y += 18f
        canvas.drawText("Date: ${formatTimestamp(assessment.createdAt)}", 36f, y, bodyPaint)
        y += 18f
        canvas.drawText("Category: ${assessment.riskCategory}", 36f, y, bodyPaint)
        y += 18f
        val probText = assessment.probability?.let { "${String.format("%.1f", it * 100)}%" }
            ?: "N/A (Demo Mode — No ML Model Connected)"
        canvas.drawText("Model-Estimated Probability: $probText", 36f, y, bodyPaint)
        y += 18f
        canvas.drawText("Model: ${assessment.modelName}", 36f, y, bodyPaint)
        y += 28f

        canvas.drawText("ENTERED PARAMETERS", 36f, y, labelPaint)
        y += 18f
        val inputs = runCatching { JSONObject(assessment.inputsJson) }.getOrNull()
        if (inputs != null) {
            val keys = inputs.keys()
            while (keys.hasNext() && y < 650f) {
                val key = keys.next()
                val value = inputs.optString(key)
                canvas.drawText("• $key: $value", 44f, y, bodyPaint)
                y += 17f
            }
        }

        y += 14f
        canvas.drawText("EXPLANATION & AWARENESS NOTES", 36f, y, labelPaint)
        y += 18f
        y = drawWrappedText(canvas, assessment.summaryText, 36f, y, 520f, bodyPaint) + 12f

        val recs = runCatching { JSONArray(assessment.recommendationsJson) }.getOrNull()
        if (recs != null) {
            for (i in 0 until recs.length()) {
                if (y > 755f) break
                y = drawWrappedText(canvas, "• ${recs.optString(i)}", 44f, y, 512f, bodyPaint) + 6f
            }
        }

        val disclaimerPaint = Paint().apply {
            color = Color.parseColor("#71808A")
            textSize = 9.5f
            isAntiAlias = true
        }
        drawWrappedText(canvas, MEDICAL_DISCLAIMER, 36f, 788f, 520f, disclaimerPaint)
    }

    private fun drawWrappedText(
        canvas: android.graphics.Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint
    ): Float {
        var y = startY
        val words = text.split(" ")
        var line = StringBuilder()
        for (word in words) {
            val testLine = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(testLine) > maxWidth) {
                canvas.drawText(line.toString(), x, y, paint)
                y += paint.textSize + 4f
                line = StringBuilder(word)
            } else {
                line = StringBuilder(testLine)
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line.toString(), x, y, paint)
            y += paint.textSize + 4f
        }
        return y
    }
}
