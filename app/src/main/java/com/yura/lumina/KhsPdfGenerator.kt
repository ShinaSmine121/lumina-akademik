package com.yura.lumina

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class KhsPdfGenerator(private val context: Context) {

    companion object {
        private const val PAGE_WIDTH = 595
        private const val PAGE_HEIGHT = 842
        private const val MARGIN = 40f

        private const val TITLE_SIZE = 22f
        private const val SUBTITLE_SIZE = 14f
        private const val HEADER_SIZE = 12f
        private const val CONTENT_SIZE = 10f
        private const val SMALL_TEXT = 9f
        private const val ROW_HEIGHT = 28f
    }

    // ===== COLOR PALETTE (PRINT SAFE) =====
    private val COLOR_PRIMARY = Color.rgb(33, 150, 243)
    private val COLOR_HEADER_BG = Color.rgb(230, 240, 250)
    private val COLOR_CARD_BG = Color.rgb(245, 245, 245)
    private val COLOR_TABLE_HEADER = Color.rgb(220, 220, 220)
    private val COLOR_ZEBRA = Color.rgb(248, 248, 248)
    private val COLOR_GRID = Color.rgb(190, 190, 190)

    fun generateKhsPdf(
        header: KhsPdfHeader,
        items: List<KhsPdfItem>
    ): File? {
        try {
            val document = PdfDocument()
            var pageNumber = 1

            var page = document.startPage(
                PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            )
            var canvas = page.canvas
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)

            canvas.drawColor(Color.WHITE)
            var y = MARGIN

            // ================= HEADER =================
            paint.color = COLOR_HEADER_BG
            canvas.drawRect(MARGIN, y - 20, PAGE_WIDTH - MARGIN, y + 60, paint)

            paint.color = COLOR_PRIMARY
            paint.textSize = TITLE_SIZE
            paint.typeface = Typeface.DEFAULT_BOLD
            canvas.drawText("UNIVERSITAS LUMINA", MARGIN + 12, y + 10, paint)

            paint.textSize = SUBTITLE_SIZE
            paint.color = Color.DKGRAY
            canvas.drawText("KARTU HASIL STUDI (KHS)", MARGIN + 12, y + 35, paint)

            y += 90

            // ================= CARD MAHASISWA =================
            paint.color = COLOR_CARD_BG
            canvas.drawRoundRect(
                MARGIN,
                y,
                PAGE_WIDTH - MARGIN,
                y + 80,
                10f,
                10f,
                paint
            )

            paint.color = Color.BLACK
            paint.textSize = HEADER_SIZE
            paint.typeface = Typeface.DEFAULT_BOLD

            canvas.drawText("Nama", MARGIN + 12, y + 22, paint)
            canvas.drawText(": ${header.nama}", MARGIN + 80, y + 22, paint)

            canvas.drawText("NIM", MARGIN + 320, y + 22, paint)
            canvas.drawText(": ${header.nim}", MARGIN + 380, y + 22, paint)

            paint.typeface = Typeface.DEFAULT
            canvas.drawText("Program Studi", MARGIN + 12, y + 45, paint)
            canvas.drawText(": ${header.programStudi}", MARGIN + 120, y + 45, paint)

            canvas.drawText("Semester", MARGIN + 320, y + 45, paint)
            canvas.drawText(": ${header.semesterAktif}", MARGIN + 380, y + 45, paint)

            canvas.drawText("Tahun Ajaran", MARGIN + 12, y + 68, paint)
            canvas.drawText(": ${header.tahunAjaran}", MARGIN + 120, y + 68, paint)

            y += 100

            // ================= STATISTIK =================
            paint.color = COLOR_HEADER_BG
            canvas.drawRoundRect(
                MARGIN,
                y,
                PAGE_WIDTH - MARGIN,
                y + 45,
                8f,
                8f,
                paint
            )

            paint.color = Color.BLACK
            paint.textSize = HEADER_SIZE
            paint.typeface = Typeface.DEFAULT_BOLD

            canvas.drawText("IP Semester", MARGIN + 20, y + 28, paint)
            canvas.drawText(String.format("%.2f", header.ipSemester), MARGIN + 110, y + 28, paint)

            canvas.drawText("IPK", MARGIN + 180, y + 28, paint)
            canvas.drawText(String.format("%.2f", header.ipk), MARGIN + 220, y + 28, paint)

            canvas.drawText("SKS Semester", MARGIN + 300, y + 28, paint)
            canvas.drawText(header.sksSemester.toString(), MARGIN + 410, y + 28, paint)

            canvas.drawText("Total SKS", MARGIN + 470, y + 28, paint)
            canvas.drawText(header.sksTotal.toString(), MARGIN + 540, y + 28, paint)

            y += 70

            // ================= TABLE HEADER =================
            drawTableHeader(canvas, paint, y)
            y += ROW_HEIGHT

            // ================= TABLE CONTENT =================
            items.forEachIndexed { index, item ->
                if (y > PAGE_HEIGHT - 120) {
                    document.finishPage(page)
                    pageNumber++
                    page = document.startPage(
                        PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                    )
                    canvas = page.canvas
                    canvas.drawColor(Color.WHITE)
                    y = MARGIN
                    drawTableHeader(canvas, paint, y)
                    y += ROW_HEIGHT
                }

                if (index % 2 == 0) {
                    paint.color = COLOR_ZEBRA
                    canvas.drawRect(MARGIN, y - 18, PAGE_WIDTH - MARGIN, y + 10, paint)
                }

                drawTableRow(canvas, paint, item, y)
                y += ROW_HEIGHT
            }

            y += 40

            // ================= FOOTER =================
            paint.color = Color.BLACK
            paint.textSize = CONTENT_SIZE
            paint.typeface = Typeface.DEFAULT

            val date = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(Date())
            canvas.drawText("Kendari, $date", MARGIN, y, paint)

            y += 35
            canvas.drawText("Dosen Wali", MARGIN + 40, y, paint)
            canvas.drawText("Mahasiswa", PAGE_WIDTH - MARGIN - 120, y, paint)

            y += 35
            canvas.drawText("(___________________)", MARGIN + 20, y, paint)
            canvas.drawText("(___________________)", PAGE_WIDTH - MARGIN - 160, y, paint)

            document.finishPage(page)

            val fileName = "KHS_${header.nim}_${System.currentTimeMillis()}.pdf"
            val file = getOutputFile(fileName)
            document.writeTo(FileOutputStream(file))
            document.close()

            return file

        } catch (e: Exception) {
            Toast.makeText(context, "Gagal membuat PDF: ${e.message}", Toast.LENGTH_SHORT).show()
            return null
        }
    }

    // ================= TABLE FUNCTIONS =================

    private fun drawTableHeader(canvas: Canvas, paint: Paint, y: Float) {
        paint.color = COLOR_TABLE_HEADER
        canvas.drawRect(MARGIN, y - 20, PAGE_WIDTH - MARGIN, y + 8, paint)

        paint.color = Color.BLACK
        paint.textSize = CONTENT_SIZE
        paint.typeface = Typeface.DEFAULT_BOLD

        val headers = arrayOf("No", "Kode", "Mata Kuliah", "SKS", "Nilai", "Huruf", "Mutu", "Dosen")
        val widths = floatArrayOf(25f, 50f, 150f, 30f, 40f, 35f, 35f, 130f)

        var x = MARGIN + 6
        headers.forEachIndexed { i, text ->
            canvas.drawText(text, x, y, paint)
            x += widths[i]
        }
    }

    private fun drawTableRow(canvas: Canvas, paint: Paint, item: KhsPdfItem, y: Float) {
        paint.textSize = SMALL_TEXT
        paint.typeface = Typeface.DEFAULT
        paint.color = Color.BLACK

        val data = arrayOf(
            item.no.toString(),
            item.kodeMk,
            item.mataKuliah.take(30),
            item.sks.toString(),
            String.format("%.1f", item.nilaiAngka),
            item.nilaiHuruf,
            String.format("%.1f", item.mutu),
            item.dosen.take(20)
        )

        val widths = floatArrayOf(25f, 50f, 150f, 30f, 40f, 35f, 35f, 130f)

        var x = MARGIN + 6
        data.forEachIndexed { i, text ->
            canvas.drawText(text, x, y, paint)
            x += widths[i]
        }
    }

    private fun getOutputFile(fileName: String): File {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
        } else {
            File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName)
        }
    }
}
