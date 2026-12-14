package com.example.skytracker.presentation.research

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream

object PdfReportGenerator {

    /**
     * Generates an on-device PDF research report using native android.graphics.pdf.PdfDocument.
     */
    fun generateResearchPdfReport(
        context: Context,
        reportTitle: String,
        sessionNote: String,
        observationsCount: Int
    ): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 page size
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val paint = Paint().apply {
            color = Color.BLACK
            textSize = 14f
            isAntiAlias = true
        }

        val titlePaint = Paint().apply {
            color = Color.rgb(0, 176, 255) // Cyan title
            textSize = 20f
            isFakeBoldText = true
            isAntiAlias = true
        }

        canvas.drawText("NOVA RESEARCH STUDIO REPORT", 40f, 50f, titlePaint)
        canvas.drawText("Report Title: $reportTitle", 40f, 90f, paint)
        canvas.drawText("Session Notes: $sessionNote", 40f, 120f, paint)
        canvas.drawText("Total Verified Observations: $observationsCount", 40f, 150f, paint)
        canvas.drawText("Generated locally via Meeus Core & android.graphics.pdf.PdfDocument", 40f, 180f, paint)

        pdfDocument.finishPage(page)

        val outputFile = File(context.cacheDir, "nova_research_report_${System.currentTimeMillis()}.pdf")
        val outputStream = FileOutputStream(outputFile)
        pdfDocument.writeTo(outputStream)
        outputStream.close()
        pdfDocument.close()

        return outputFile
    }
}
