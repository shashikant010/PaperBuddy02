package com.example.paperbuddy.utils

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.paperbuddy.data.local.Paper
import com.example.paperbuddy.data.local.Question
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

class PdfGenerator(private val context: Context) {

    // A4 Dimensions in PostScript points (1/72 inch)
    private val PAGE_WIDTH = 595
    private val PAGE_HEIGHT = 842
    private val MARGIN = 50f
    private val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN * 2)

    fun generateAndSharePdf(paper: Paper, questions: List<Question>) {
        val pdfDocument = PdfDocument()
        val paint = Paint()
        val textPaint = TextPaint(paint) // Needed for StaticLayout

        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas
        var yPosition = MARGIN

        // --- Draw Header (Only on First Page) ---
        yPosition = drawHeader(canvas, paint, paper, yPosition)

        // --- Draw Questions ---
        questions.forEachIndexed { index, question ->

            // 1. Calculate required height
            val questionText = "Q${index + 1}: ${question.questionText}"
            val qHeight = calculateTextHeight(questionText, textPaint, 14f, true)

            var optionsHeight = 0f
            if (question.options.isNotEmpty()) {
                question.options.forEach { opt ->
                    optionsHeight += calculateTextHeight("A. $opt", textPaint, 14f, false) + 10f // +10 padding
                }
            } else {
                optionsHeight = 60f // Space for 2 lines for subjective answers
            }

            val totalBlockHeight = qHeight + optionsHeight + 30f // +30 buffer between questions

            // 2. Check if we need a new page
            if (yPosition + totalBlockHeight > (PAGE_HEIGHT - MARGIN)) {
                pdfDocument.finishPage(page)

                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                yPosition = MARGIN // Reset to top margin
            }

            // 3. Draw Question
            yPosition += drawMultiLineText(canvas, textPaint, questionText, 14f, true, yPosition)
            yPosition += 10f

            // 4. Draw Options or Answer Lines
            textPaint.isFakeBoldText = false
            if (question.options.isNotEmpty()) {
                question.options.forEachIndexed { optIndex, option ->
                    val label = "${('A' + optIndex)}. $option"
                    yPosition += drawMultiLineText(canvas, textPaint, label, 14f, false, yPosition, xOffset = 20f)
                    yPosition += 10f
                }
            } else {
                // Draw lines for Short Answer
                yPosition += 15f
                paint.color = Color.GRAY
                paint.strokeWidth = 1f
                canvas.drawLine(MARGIN + 20, yPosition, PAGE_WIDTH - MARGIN, yPosition, paint)
                yPosition += 25f
                canvas.drawLine(MARGIN + 20, yPosition, PAGE_WIDTH - MARGIN, yPosition, paint)
                paint.color = Color.BLACK // Reset
            }

            yPosition += 20f // Space between questions
        }

        pdfDocument.finishPage(page)

        // --- Save to Downloads and Share ---
        val fileName = "${paper.subject.replace(" ", "_")}_Exam_${System.currentTimeMillis()}.pdf"

        try {
            val savedUri = savePdfToDownloads(pdfDocument, fileName)

            if (savedUri != null) {
                Toast.makeText(context, "Saved to Downloads/$fileName", Toast.LENGTH_LONG).show()
                sharePdf(savedUri)
            } else {
                Toast.makeText(context, "Failed to save PDF", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            pdfDocument.close()
        }
    }

    /**
     * Saves the PDF document to the public Downloads folder.
     * Handles Android Q (10) Scoped Storage vs Legacy Storage.
     */
    private fun savePdfToDownloads(pdfDocument: PdfDocument, fileName: String): Uri? {
        // Strategy for Android 10 (Q) and above: Use MediaStore
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }

            val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)

            uri?.let {
                val outputStream: OutputStream? = context.contentResolver.openOutputStream(it)
                if (outputStream != null) {
                    pdfDocument.writeTo(outputStream)
                    outputStream.close()
                    return it
                }
            }
        } else {
            // Strategy for Android 9 and below: Use External Storage Public Directory
            // Note: This requires WRITE_EXTERNAL_STORAGE permission in Manifest for API < 29
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()

            val file = File(downloadsDir, fileName)
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            outputStream.close()

            // Get URI using FileProvider (Required for API 24+)
            return FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )
        }
        return null
    }

    private fun drawHeader(canvas: Canvas, paint: Paint, paper: Paper, startY: Float): Float {
        var currentY = startY
        paint.color = Color.BLACK

        // Subject
        paint.textSize = 24f
        paint.isFakeBoldText = true
        canvas.drawText(paper.subject, MARGIN, currentY + 24, paint)
        currentY += 40f

        // Details
        paint.textSize = 14f
        paint.isFakeBoldText = false
        canvas.drawText("Topic: ${paper.topic}", MARGIN, currentY, paint)
        currentY += 20f
        canvas.drawText("Class: ${paper.classGrade}   |   Time: ${paper.timeLimitMinutes} mins", MARGIN, currentY, paint)
        currentY += 15f

        // Divider
        paint.strokeWidth = 2f
        canvas.drawLine(MARGIN, currentY, PAGE_WIDTH - MARGIN, currentY, paint)

        return currentY + 40f // Return new Y position
    }

    private fun drawMultiLineText(
        canvas: Canvas,
        textPaint: TextPaint,
        text: String,
        textSize: Float,
        isBold: Boolean,
        yPos: Float,
        xOffset: Float = 0f
    ): Float {
        textPaint.textSize = textSize
        textPaint.isFakeBoldText = isBold
        textPaint.color = Color.BLACK

        val staticLayout = StaticLayout.Builder.obtain(
            text, 0, text.length, textPaint, (CONTENT_WIDTH - xOffset).toInt()
        )
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, 1f)
            .setIncludePad(false)
            .build()

        canvas.save()
        canvas.translate(MARGIN + xOffset, yPos)
        staticLayout.draw(canvas)
        canvas.restore()

        return staticLayout.height.toFloat()
    }

    private fun calculateTextHeight(text: String, textPaint: TextPaint, textSize: Float, isBold: Boolean): Float {
        textPaint.textSize = textSize
        textPaint.isFakeBoldText = isBold

        val staticLayout = StaticLayout.Builder.obtain(
            text, 0, text.length, textPaint, CONTENT_WIDTH.toInt()
        ).build()

        return staticLayout.height.toFloat()
    }

    private fun sharePdf(uri: Uri) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(intent, "Share PDF via"))
    }
}